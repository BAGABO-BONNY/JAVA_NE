package com.spring.JavaT.tariff.dto;

import com.spring.JavaT.common.TariffType;
import com.spring.JavaT.common.UtilityType;
import com.spring.JavaT.common.validation.ValidTariffRequest;
import com.spring.JavaT.common.validation.ValidationGroups;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@ValidTariffRequest(groups = ValidationGroups.OnCreate.class)
@Schema(description = "Create tariff version — Task 4 (ADMIN only)")
public class CreateTariffRequest {

    @NotBlank(groups = ValidationGroups.OnCreate.class)
    @Schema(description = "Tariff name", example = "Water Flat v2")
    private String name;

    @NotNull(groups = ValidationGroups.OnCreate.class)
    @Schema(description = "WATER or ELECTRICITY")
    private UtilityType utilityType;

    @NotNull(groups = ValidationGroups.OnCreate.class)
    @Schema(description = "FLAT = single rate per unit; TIERED = two consumption bands")
    private TariffType tariffType;

    @Schema(description = "Rate per unit (FRW) — required for FLAT", example = "350.00")
    @DecimalMin(value = "0.01", groups = ValidationGroups.OnCreate.class)
    private BigDecimal ratePerUnit;

    @Schema(description = "Tier-1 upper limit in units — required for TIERED", example = "100")
    private BigDecimal tier1Limit;

    @Schema(description = "Tier-1 rate (FRW/unit) — required for TIERED", example = "120")
    private BigDecimal tier1Rate;

    @Schema(description = "Tier-2 rate (FRW/unit) above tier1Limit — required for TIERED", example = "180")
    private BigDecimal tier2Rate;

    @NotNull(groups = ValidationGroups.OnCreate.class)
    @DecimalMin(value = "0", groups = ValidationGroups.OnCreate.class)
    @Schema(description = "Fixed monthly service charge (FRW)", example = "500")
    private BigDecimal fixedCharge;

    @NotNull(groups = ValidationGroups.OnCreate.class)
    @DecimalMin(value = "0", groups = ValidationGroups.OnCreate.class)
    @Schema(description = "VAT / tax percentage applied to subtotal", example = "18")
    private BigDecimal vatRate;

    @NotNull(groups = ValidationGroups.OnCreate.class)
    @DecimalMin(value = "0", groups = ValidationGroups.OnCreate.class)
    @Schema(description = "Late payment penalty percentage", example = "5")
    private BigDecimal penaltyRate;

    @NotNull(groups = ValidationGroups.OnCreate.class)
    @FutureOrPresent(message = "New tariffs apply to future billing cycles — effectiveFrom cannot be in the past",
            groups = ValidationGroups.OnCreate.class)
    @Schema(description = "Date from which this version applies (future cycles only)", example = "2026-07-01")
    private LocalDate effectiveFrom;
}
