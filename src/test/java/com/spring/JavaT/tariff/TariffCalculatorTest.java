package com.spring.JavaT.tariff;

import com.spring.JavaT.common.TariffType;
import com.spring.JavaT.common.UtilityType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Verifies Task 4 tariff, tax, and penalty calculations. */
class TariffCalculatorTest {

    private TariffCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new TariffCalculator();
    }

    @Test
    void flatTariff_consumptionCharge() {
        Tariff flat = Tariff.builder()
                .tariffType(TariffType.FLAT)
                .ratePerUnit(new BigDecimal("350"))
                .fixedCharge(new BigDecimal("500"))
                .vatRate(new BigDecimal("18"))
                .penaltyRate(new BigDecimal("5"))
                .build();

        BigDecimal charge = calculator.calculateConsumptionCharge(flat, new BigDecimal("25"));
        assertEquals(new BigDecimal("8750.00"), charge);
    }

    @Test
    void tieredTariff_withinTier1() {
        Tariff tiered = tieredTariff();
        BigDecimal charge = calculator.calculateConsumptionCharge(tiered, new BigDecimal("80"));
        assertEquals(new BigDecimal("9600.00"), charge); // 80 * 120
    }

    @Test
    void tieredTariff_spansBothTiers() {
        Tariff tiered = tieredTariff();
        BigDecimal charge = calculator.calculateConsumptionCharge(tiered, new BigDecimal("150"));
        // tier1: 100*120=12000, tier2: 50*180=9000 → 21000
        assertEquals(new BigDecimal("21000.00"), charge);
    }

    @Test
    void vatAppliedToSubtotal() {
        Tariff tariff = flatTariff();
        BigDecimal subtotal = new BigDecimal("9250"); // 8750 + 500 fixed
        assertEquals(new BigDecimal("1665.00"), calculator.calculateTax(subtotal, tariff));
    }

    @Test
    void penaltyAppliedToSubtotal() {
        Tariff tariff = flatTariff();
        BigDecimal subtotal = new BigDecimal("9250");
        assertEquals(new BigDecimal("462.50"), calculator.calculatePenalty(subtotal, tariff));
    }

    private Tariff flatTariff() {
        return Tariff.builder()
                .utilityType(UtilityType.WATER)
                .tariffType(TariffType.FLAT)
                .version(1)
                .ratePerUnit(new BigDecimal("350"))
                .fixedCharge(new BigDecimal("500"))
                .vatRate(new BigDecimal("18"))
                .penaltyRate(new BigDecimal("5"))
                .build();
    }

    private Tariff tieredTariff() {
        return Tariff.builder()
                .utilityType(UtilityType.ELECTRICITY)
                .tariffType(TariffType.TIERED)
                .version(1)
                .tier1Limit(new BigDecimal("100"))
                .tier1Rate(new BigDecimal("120"))
                .tier2Rate(new BigDecimal("180"))
                .fixedCharge(new BigDecimal("1000"))
                .vatRate(new BigDecimal("18"))
                .penaltyRate(new BigDecimal("5"))
                .build();
    }
}
