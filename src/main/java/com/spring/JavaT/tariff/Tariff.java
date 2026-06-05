package com.spring.JavaT.tariff;

import com.spring.JavaT.common.BaseEntity;
import com.spring.JavaT.common.TariffType;
import com.spring.JavaT.common.UtilityType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "tariffs")
public class Tariff extends BaseEntity {

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "utility_type", nullable = false, length = 20)
    private UtilityType utilityType;

    @Enumerated(EnumType.STRING)
    @Column(name = "tariff_type", nullable = false, length = 20)
    private TariffType tariffType;

    @Column(name = "version", nullable = false)
    private int version;

    @Column(name = "rate_per_unit")
    private BigDecimal ratePerUnit;

    @Column(name = "tier1_limit")
    private BigDecimal tier1Limit;

    @Column(name = "tier1_rate")
    private BigDecimal tier1Rate;

    @Column(name = "tier2_rate")
    private BigDecimal tier2Rate;

    @Column(name = "fixed_charge", nullable = false)
    private BigDecimal fixedCharge;

    @Column(name = "vat_rate", nullable = false)
    private BigDecimal vatRate;

    @Column(name = "penalty_rate", nullable = false)
    private BigDecimal penaltyRate;

    @Column(name = "effective_from", nullable = false)
    private LocalDate effectiveFrom;

    @Column(name = "effective_to")
    private LocalDate effectiveTo;
}
