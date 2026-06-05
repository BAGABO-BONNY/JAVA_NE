package com.spring.JavaT.billing;

import com.spring.JavaT.common.EntityStatus;
import com.spring.JavaT.customer.Customer;
import com.spring.JavaT.exception.BusinessException;
import com.spring.JavaT.exception.ResourceNotFoundException;
import com.spring.JavaT.meter.Meter;
import com.spring.JavaT.payment.PaymentRepository;
import com.spring.JavaT.notification.NotificationEmailService;
import com.spring.JavaT.reading.MeterReading;
import com.spring.JavaT.reading.MeterReadingService;
import com.spring.JavaT.tariff.Tariff;
import com.spring.JavaT.tariff.TariffCalculator;
import com.spring.JavaT.tariff.TariffService;
import com.spring.JavaT.billing.dto.BillDto;
import com.spring.JavaT.billing.dto.GenerateBillRequest;
import com.spring.JavaT.user.User;
import com.spring.JavaT.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/**
 * Task 4/5: Bill generation from meter readings and payment total synchronization.
 * Triggers (V17) fire on bill insert; {@link com.spring.JavaT.notification.NotificationEmailService}
 * sends the resulting notification by email.
 */
@Service
@RequiredArgsConstructor
public class BillService {

    private final BillRepository billRepository;
    private final PaymentRepository paymentRepository;
    private final MeterReadingService readingService;
    private final TariffService tariffService;
    private final TariffCalculator tariffCalculator;
    private final UserRepository userRepository;
    private final NotificationEmailService notificationEmailService;

    @Transactional
    public BillDto generate(GenerateBillRequest request) {
        MeterReading reading = readingService.findOrThrow(request.getMeterReadingId());
        Meter meter = reading.getMeter();
        Customer customer = meter.getCustomer();

        if (!customer.isActive()) {
            throw new BusinessException("Inactive customers cannot receive bills",
                    HttpStatus.BAD_REQUEST, "CUSTOMER_INACTIVE");
        }
        if (!meter.isActive()) {
            throw new BusinessException("Inactive meters cannot be billed",
                    HttpStatus.BAD_REQUEST, "METER_INACTIVE");
        }
        if (billRepository.findByMeterIdAndBillingMonthAndBillingYear(
                meter.getId(), reading.getReadingMonth(), reading.getReadingYear()).isPresent()) {
            throw new BusinessException("Bill already exists for this meter and period",
                    HttpStatus.CONFLICT, "BILL_EXISTS");
        }

        Tariff tariff = tariffService.findActiveForReading(meter, reading.getReadingDate());
        BigDecimal consumption = reading.getConsumption();
        BigDecimal consumptionCharge = tariffCalculator.calculateConsumptionCharge(tariff, consumption);
        BigDecimal subtotal = consumptionCharge.add(tariff.getFixedCharge());
        BigDecimal taxAmount = tariffCalculator.calculateTax(subtotal, tariff);
        BigDecimal penaltyAmount = request.isApplyPenalty()
                ? tariffCalculator.calculatePenalty(subtotal, tariff) : BigDecimal.ZERO;
        BigDecimal total = subtotal.add(taxAmount).add(penaltyAmount);

        Bill bill = Bill.builder()
                .customer(customer)
                .meter(meter)
                .meterReading(reading)
                .tariff(tariff)
                .billingMonth(reading.getReadingMonth())
                .billingYear(reading.getReadingYear())
                .consumption(consumption)
                .consumptionCharge(consumptionCharge)
                .fixedCharge(tariff.getFixedCharge())
                .taxAmount(taxAmount)
                .penaltyAmount(penaltyAmount)
                .totalAmount(total)
                .amountPaid(BigDecimal.ZERO)
                .outstandingBalance(total)
                .billStatus(BillStatus.ISSUED)
                .dueDate(reading.getReadingDate().plusDays(30))
                .build();
        bill.setStatus(EntityStatus.ACTIVE);
        Bill saved = billRepository.save(bill);
        billRepository.flush();
        notificationEmailService.dispatchPendingForBill(saved.getId());
        return toDto(saved);
    }

    @Transactional
    public BillDto approve(Long billId, String approverEmail) {
        Bill bill = findOrThrow(billId);
        if (bill.getBillStatus() == BillStatus.PAID) {
            throw new BusinessException("Paid bills cannot be approved", HttpStatus.BAD_REQUEST);
        }
        User approver = userRepository.findByEmail(approverEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", approverEmail));
        bill.setBillStatus(BillStatus.APPROVED);
        bill.setApprovedBy(approver);
        bill.setApprovedAt(Instant.now());
        return toDto(billRepository.save(bill));
    }

    @Transactional(readOnly = true)
    public List<BillDto> getAll() {
        return billRepository.findAll().stream().filter(b -> !b.isDeleted()).map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<BillDto> getByCustomerId(Long customerId) {
        return billRepository.findByCustomerIdOrderByCreatedAtDesc(customerId).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public BillDto getById(Long id) {
        return toDto(findOrThrow(id));
    }

    public Bill findOrThrow(Long id) {
        return billRepository.findById(id)
                .filter(b -> !b.isDeleted())
                .orElseThrow(() -> new ResourceNotFoundException("Bill", "id", id));
    }

    /**
     * Recalculates amountPaid, outstandingBalance, and PAID status from payment records.
     * Called after each payment (DB trigger also updates for notifications).
     */
    @Transactional
    public Bill syncPaymentTotals(Long billId) {
        Bill bill = findOrThrow(billId);
        BigDecimal totalPaid = paymentRepository.sumAmountByBillId(billId);
        bill.setAmountPaid(totalPaid);

        BigDecimal outstanding = bill.getTotalAmount().subtract(totalPaid);
        if (outstanding.compareTo(BigDecimal.ZERO) < 0) {
            outstanding = BigDecimal.ZERO;
        }
        bill.setOutstandingBalance(outstanding);

        if (totalPaid.compareTo(bill.getTotalAmount()) >= 0) {
            bill.setBillStatus(BillStatus.PAID);
            bill.setOutstandingBalance(BigDecimal.ZERO);
            bill.setAmountPaid(bill.getTotalAmount());
        }

        return billRepository.save(bill);
    }

    private BillDto toDto(Bill b) {
        return BillDto.builder()
                .id(b.getId())
                .customerId(b.getCustomer().getId())
                .customerName(b.getCustomer().getFullName())
                .meterId(b.getMeter().getId())
                .meterNumber(b.getMeter().getMeterNumber())
                .billingMonth(b.getBillingMonth())
                .billingYear(b.getBillingYear())
                .consumption(b.getConsumption())
                .consumptionCharge(b.getConsumptionCharge())
                .fixedCharge(b.getFixedCharge())
                .taxAmount(b.getTaxAmount())
                .penaltyAmount(b.getPenaltyAmount())
                .totalAmount(b.getTotalAmount())
                .amountPaid(b.getAmountPaid())
                .outstandingBalance(b.getOutstandingBalance())
                .billStatus(b.getBillStatus())
                .dueDate(b.getDueDate())
                .tariffVersion(b.getTariff().getVersion())
                .tariffName(b.getTariff().getName())
                .createdAt(b.getCreatedAt())
                .build();
    }
}
