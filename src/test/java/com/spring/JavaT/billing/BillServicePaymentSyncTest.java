package com.spring.JavaT.billing;

import com.spring.JavaT.billing.BillStatus;
import com.spring.JavaT.payment.PaymentRepository;
import com.spring.JavaT.reading.MeterReadingService;
import com.spring.JavaT.tariff.TariffCalculator;
import com.spring.JavaT.tariff.TariffService;
import com.spring.JavaT.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BillServicePaymentSyncTest {

    @Mock private BillRepository billRepository;
    @Mock private PaymentRepository paymentRepository;
    @Mock private MeterReadingService readingService;
    @Mock private TariffService tariffService;
    @Mock private TariffCalculator tariffCalculator;
    @Mock private UserRepository userRepository;

    @InjectMocks private BillService billService;

    @Test
    void syncPaymentTotals_partialPayment() {
        Bill bill = Bill.builder()
                .totalAmount(new BigDecimal("10000"))
                .amountPaid(BigDecimal.ZERO)
                .outstandingBalance(new BigDecimal("10000"))
                .billStatus(BillStatus.ISSUED)
                .build();
        bill.setId(1L);

        when(billRepository.findById(1L)).thenReturn(Optional.of(bill));
        when(paymentRepository.sumAmountByBillId(1L)).thenReturn(new BigDecimal("4000"));
        when(billRepository.save(bill)).thenReturn(bill);

        Bill synced = billService.syncPaymentTotals(1L);

        assertEquals(new BigDecimal("4000"), synced.getAmountPaid());
        assertEquals(new BigDecimal("6000"), synced.getOutstandingBalance());
        assertEquals(BillStatus.ISSUED, synced.getBillStatus());
    }

    @Test
    void syncPaymentTotals_fullPayment_marksPaid() {
        Bill bill = Bill.builder()
                .totalAmount(new BigDecimal("10000"))
                .amountPaid(new BigDecimal("4000"))
                .outstandingBalance(new BigDecimal("6000"))
                .billStatus(BillStatus.ISSUED)
                .build();
        bill.setId(1L);

        when(billRepository.findById(1L)).thenReturn(Optional.of(bill));
        when(paymentRepository.sumAmountByBillId(1L)).thenReturn(new BigDecimal("10000"));
        when(billRepository.save(bill)).thenReturn(bill);

        Bill synced = billService.syncPaymentTotals(1L);

        assertEquals(BillStatus.PAID, synced.getBillStatus());
        assertEquals(BigDecimal.ZERO, synced.getOutstandingBalance());
        assertEquals(new BigDecimal("10000"), synced.getAmountPaid());
    }
}
