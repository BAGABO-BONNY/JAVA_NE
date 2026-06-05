package com.spring.JavaT.tariff.dto;

import com.spring.JavaT.common.EntityStatus;
import com.spring.JavaT.common.TariffType;
import com.spring.JavaT.common.UtilityType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Getter
@Builder
@Schema(description = "Tariff configuration")
public class TariffDto {
    private Long id;
    private String name;
    private UtilityType utilityType;
    private TariffType tariffType;
    private int version;
    private BigDecimal ratePerUnit;
    private BigDecimal tier1Limit;
    private BigDecimal tier1Rate;
    private BigDecimal tier2Rate;
    private BigDecimal fixedCharge;
    private BigDecimal vatRate;
    private BigDecimal penaltyRate;
    private LocalDate effectiveFrom;
    private LocalDate effectiveTo;
    private EntityStatus status;
    private Instant createdAt;
}
