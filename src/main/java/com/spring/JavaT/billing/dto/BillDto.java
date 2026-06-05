package com.spring.JavaT.billing.dto;

import com.spring.JavaT.billing.BillStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Getter
@Builder
@Schema(description = "Utility bill")
public class BillDto {
    private Long id;
    private Long customerId;
    private String customerName;
    private Long meterId;
    private String meterNumber;
    private int billingMonth;
    private int billingYear;
    private BigDecimal consumption;
    private BigDecimal consumptionCharge;
    private BigDecimal fixedCharge;
    private BigDecimal taxAmount;
    private BigDecimal penaltyAmount;
    private BigDecimal totalAmount;
    private BigDecimal amountPaid;
    private BigDecimal outstandingBalance;
    private BillStatus billStatus;
    private LocalDate dueDate;
    @Schema(description = "Tariff version snapshot used for this bill")
    private Integer tariffVersion;
    private String tariffName;
    private Instant createdAt;
}
