package com.spring.JavaT.payment.dto;

import com.spring.JavaT.billing.BillStatus;
import com.spring.JavaT.common.validation.ValidationGroups;
import com.spring.JavaT.payment.PaymentMethod;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@Schema(description = "Record customer payment — Task 5")
public class RecordPaymentRequest {

    @Schema(description = "Bill reference (bill ID)", example = "1")
    @NotNull(message = "Bill reference is required", groups = ValidationGroups.OnCreate.class)
    private Long billId;

    @Schema(description = "Amount paid in FRW (partial or full)", example = "5000.00")
    @NotNull(message = "Amount is required", groups = ValidationGroups.OnCreate.class)
    @Positive(message = "Amount must be positive", groups = ValidationGroups.OnCreate.class)
    private BigDecimal amount;

    @Schema(description = "Payment channel", example = "MOBILE_MONEY")
    @NotNull(message = "Payment method is required", groups = ValidationGroups.OnCreate.class)
    private PaymentMethod paymentMethod;

    @Schema(description = "Date payment was received", example = "2026-05-10")
    @NotNull(message = "Payment date is required", groups = ValidationGroups.OnCreate.class)
    @PastOrPresent(message = "Payment date cannot be in the future", groups = ValidationGroups.OnCreate.class)
    private LocalDate paymentDate;

    @Schema(description = "External transaction reference (optional)", example = "MM-123456")
    private String referenceNumber;
}
