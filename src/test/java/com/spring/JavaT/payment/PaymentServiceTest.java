package com.spring.JavaT.payment;

import com.spring.JavaT.billing.Bill;
import com.spring.JavaT.billing.BillService;
import com.spring.JavaT.billing.BillStatus;
import com.spring.JavaT.payment.dto.RecordPaymentRequest;
import com.spring.JavaT.notification.NotificationEmailService;
import com.spring.JavaT.user.User;
import com.spring.JavaT.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock private PaymentRepository paymentRepository;
    @Mock private BillService billService;
    @Mock private UserRepository userRepository;
    @Mock private NotificationEmailService notificationEmailService;

    @InjectMocks private PaymentService paymentService;

    @Test
    void partialPayment_updatesOutstandingBalance() {
        Bill bill = unpaidBill(new BigDecimal("10000"), new BigDecimal("10000"));
        User finance = User.builder().email("finance@wasac.rw").build();

        when(billService.findOrThrow(1L)).thenReturn(bill);
        when(userRepository.findByEmail("finance@wasac.rw")).thenReturn(java.util.Optional.of(finance));
        when(paymentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Bill afterPartial = unpaidBill(new BigDecimal("10000"), new BigDecimal("6000"));
        afterPartial.setAmountPaid(new BigDecimal("4000"));
        when(billService.syncPaymentTotals(1L)).thenReturn(afterPartial);

        RecordPaymentRequest req = new RecordPaymentRequest();
        req.setBillId(1L);
        req.setAmount(new BigDecimal("4000"));
        req.setPaymentMethod(PaymentMethod.MOBILE_MONEY);
        req.setPaymentDate(LocalDate.now());

        var result = paymentService.record(req, "finance@wasac.rw");

        assertEquals(new BigDecimal("4000"), result.getAmount());
        assertEquals(new BigDecimal("6000"), result.getOutstandingBalance());
        assertEquals(BillStatus.ISSUED, result.getBillStatus());
        verify(billService).syncPaymentTotals(1L);
    }

    @Test
    void fullPayment_marksBillPaid() {
        Bill bill = unpaidBill(new BigDecimal("10000"), new BigDecimal("6000"));
        bill.setAmountPaid(new BigDecimal("4000"));
        User finance = User.builder().email("finance@wasac.rw").build();

        when(billService.findOrThrow(1L)).thenReturn(bill);
        when(userRepository.findByEmail("finance@wasac.rw")).thenReturn(java.util.Optional.of(finance));
        when(paymentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Bill paid = unpaidBill(new BigDecimal("10000"), BigDecimal.ZERO);
        paid.setAmountPaid(new BigDecimal("10000"));
        paid.setBillStatus(BillStatus.PAID);
        when(billService.syncPaymentTotals(1L)).thenReturn(paid);

        RecordPaymentRequest req = new RecordPaymentRequest();
        req.setBillId(1L);
        req.setAmount(new BigDecimal("6000"));
        req.setPaymentMethod(PaymentMethod.CASH);
        req.setPaymentDate(LocalDate.now());

        var result = paymentService.record(req, "finance@wasac.rw");

        assertEquals(BillStatus.PAID, result.getBillStatus());
        assertEquals(BigDecimal.ZERO, result.getOutstandingBalance());
        assertEquals(new BigDecimal("10000"), result.getTotalPaidOnBill());
    }

    @Test
    void overpayment_rejected() {
        Bill bill = unpaidBill(new BigDecimal("10000"), new BigDecimal("3000"));

        when(billService.findOrThrow(1L)).thenReturn(bill);

        RecordPaymentRequest req = new RecordPaymentRequest();
        req.setBillId(1L);
        req.setAmount(new BigDecimal("5000"));
        req.setPaymentMethod(PaymentMethod.CASH);
        req.setPaymentDate(LocalDate.now());

        assertThrows(com.spring.JavaT.exception.BusinessException.class,
                () -> paymentService.record(req, "finance@wasac.rw"));
        verify(paymentRepository, never()).save(any());
    }

    private Bill unpaidBill(BigDecimal total, BigDecimal outstanding) {
        Bill bill = Bill.builder()
                .totalAmount(total)
                .amountPaid(total.subtract(outstanding))
                .outstandingBalance(outstanding)
                .billStatus(BillStatus.ISSUED)
                .build();
        bill.setId(1L);
        return bill;
    }
}
