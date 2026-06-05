package com.spring.JavaT.payment;

import com.spring.JavaT.billing.Bill;
import com.spring.JavaT.billing.BillService;
import com.spring.JavaT.billing.BillStatus;
import com.spring.JavaT.common.EntityStatus;
import com.spring.JavaT.exception.BusinessException;
import com.spring.JavaT.exception.ResourceNotFoundException;
import com.spring.JavaT.payment.dto.PaymentDto;
import com.spring.JavaT.payment.dto.RecordPaymentRequest;
import com.spring.JavaT.user.User;
import com.spring.JavaT.user.UserRepository;
import com.spring.JavaT.notification.NotificationEmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Task 5: Records partial and full customer payments against a bill reference.
 * Rejects overpayment; syncs outstanding balance; marks bill PAID at zero.
 * Task 6: Dispatches payment notification email after DB trigger inserts the row.
 */
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BillService billService;
    private final UserRepository userRepository;
    private final NotificationEmailService notificationEmailService;

    /**
     * Records a partial or full payment against a bill.
     * Updates outstanding balance and marks bill PAID when total paid >= bill total.
     */
    @Transactional
    public PaymentDto record(RecordPaymentRequest request, String recorderEmail) {
        Bill bill = billService.findOrThrow(request.getBillId());

        if (bill.getBillStatus() == BillStatus.PAID) {
            throw new BusinessException("Bill is already fully paid", HttpStatus.BAD_REQUEST, "BILL_PAID");
        }
        if (bill.getBillStatus() == BillStatus.CANCELLED) {
            throw new BusinessException("Cannot pay a cancelled bill", HttpStatus.BAD_REQUEST);
        }
        if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Payment amount must be positive", HttpStatus.BAD_REQUEST);
        }

        BigDecimal outstanding = bill.getOutstandingBalance();
        if (request.getAmount().compareTo(outstanding) > 0) {
            throw new BusinessException(
                    "Payment amount " + request.getAmount() + " FRW exceeds outstanding balance "
                            + outstanding + " FRW",
                    HttpStatus.BAD_REQUEST, "OVERPAYMENT");
        }

        User recorder = userRepository.findByEmail(recorderEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", recorderEmail));

        Payment payment = Payment.builder()
                .bill(bill)
                .amount(request.getAmount())
                .paymentMethod(request.getPaymentMethod())
                .paymentDate(request.getPaymentDate())
                .referenceNumber(request.getReferenceNumber())
                .recordedBy(recorder)
                .build();
        payment.setStatus(EntityStatus.ACTIVE);
        paymentRepository.save(payment);
        paymentRepository.flush();

        Bill updated = billService.syncPaymentTotals(bill.getId());
        notificationEmailService.dispatchPendingForBill(bill.getId());
        return toDto(payment, updated);
    }

    @Transactional(readOnly = true)
    public List<PaymentDto> getByBillId(Long billId) {
        Bill bill = billService.findOrThrow(billId);
        return paymentRepository.findByBillIdOrderByPaymentDateDesc(billId).stream()
                .filter(p -> !p.isDeleted())
                .map(p -> toDto(p, bill))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PaymentDto> getAll() {
        return paymentRepository.findAll().stream()
                .filter(p -> !p.isDeleted())
                .map(p -> toDto(p, p.getBill()))
                .toList();
    }

    private PaymentDto toDto(Payment p, Bill bill) {
        return PaymentDto.builder()
                .id(p.getId())
                .billId(bill.getId())
                .billReference("BILL-" + bill.getId())
                .amount(p.getAmount())
                .paymentMethod(p.getPaymentMethod())
                .paymentDate(p.getPaymentDate())
                .referenceNumber(p.getReferenceNumber())
                .recordedByEmail(p.getRecordedBy() != null ? p.getRecordedBy().getEmail() : null)
                .billTotalAmount(bill.getTotalAmount())
                .totalPaidOnBill(bill.getAmountPaid())
                .outstandingBalance(bill.getOutstandingBalance())
                .billStatus(bill.getBillStatus())
                .createdAt(p.getCreatedAt())
                .build();
    }
}
