package com.spring.JavaT.reading.dto;

import com.spring.JavaT.common.validation.ValidMeterReading;
import com.spring.JavaT.common.validation.ValidationGroups;
import com.spring.JavaT.common.validation.ValidationMessages;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@ValidMeterReading(groups = ValidationGroups.OnCreate.class)
@Schema(description = "Capture meter reading — Task 3 (operator only)")
public class CaptureReadingRequest {

    @Schema(description = "Meter ID", example = "1")
    @NotNull(message = "Meter is required", groups = ValidationGroups.OnCreate.class)
    private Long meterId;

    @Schema(description = "Previous meter reading", example = "120.00")
    @NotNull(message = "Previous reading is required", groups = ValidationGroups.OnCreate.class)
    @DecimalMin(value = "0", inclusive = true, message = ValidationMessages.POSITIVE_OR_ZERO,
            groups = ValidationGroups.OnCreate.class)
    private BigDecimal previousReading;

    @Schema(description = "Current meter reading (must be > previous)", example = "145.00")
    @NotNull(message = "Current reading is required", groups = ValidationGroups.OnCreate.class)
    @DecimalMin(value = "0", inclusive = false, message = ValidationMessages.POSITIVE,
            groups = ValidationGroups.OnCreate.class)
    private BigDecimal currentReading;

    @Schema(description = "Date the reading was taken", example = "2026-05-01")
    @NotNull(message = ValidationMessages.DATE_REQUIRED, groups = ValidationGroups.OnCreate.class)
    @PastOrPresent(message = ValidationMessages.DATE_PAST_OR_NOW, groups = ValidationGroups.OnCreate.class)
    private LocalDate readingDate;
}
