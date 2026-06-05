package com.spring.JavaT.payment.dto;

import com.spring.JavaT.billing.BillStatus;
import com.spring.JavaT.payment.PaymentMethod;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Getter
@Builder
@Schema(description = "Payment record with updated bill balance")
public class PaymentDto {

    private Long id;

    @Schema(description = "Bill reference (ID)", example = "1")
    private Long billId;

    @Schema(description = "Human-readable bill reference", example = "BILL-1")
    private String billReference;

    @Schema(description = "Amount paid in this transaction")
    private BigDecimal amount;

    private PaymentMethod paymentMethod;
    private LocalDate paymentDate;
    private String referenceNumber;
    private String recordedByEmail;

    @Schema(description = "Bill total amount")
    private BigDecimal billTotalAmount;

    @Schema(description = "Total paid on bill after this payment")
    private BigDecimal totalPaidOnBill;

    @Schema(description = "Remaining balance after this payment")
    private BigDecimal outstandingBalance;

    @Schema(description = "PAID when balance reaches zero")
    private BillStatus billStatus;

    private Instant createdAt;
}
