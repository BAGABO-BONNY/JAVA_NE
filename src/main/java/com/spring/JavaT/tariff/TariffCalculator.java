package com.spring.JavaT.tariff;

import com.spring.JavaT.common.TariffType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class TariffCalculator {

    public BigDecimal calculateConsumptionCharge(Tariff tariff, BigDecimal consumption) {
        if (tariff.getTariffType() == TariffType.FLAT) {
            return consumption.multiply(tariff.getRatePerUnit()).setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal tier1Limit = tariff.getTier1Limit();
        BigDecimal tier1Rate = tariff.getTier1Rate();
        BigDecimal tier2Rate = tariff.getTier2Rate();
        if (consumption.compareTo(tier1Limit) <= 0) {
            return consumption.multiply(tier1Rate).setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal tier1Charge = tier1Limit.multiply(tier1Rate);
        BigDecimal tier2Units = consumption.subtract(tier1Limit);
        BigDecimal tier2Charge = tier2Units.multiply(tier2Rate);
        return tier1Charge.add(tier2Charge).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateTax(BigDecimal subtotal, Tariff tariff) {
        return subtotal.multiply(tariff.getVatRate())
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculatePenalty(BigDecimal subtotal, Tariff tariff) {
        return subtotal.multiply(tariff.getPenaltyRate())
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }
}
