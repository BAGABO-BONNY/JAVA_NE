package com.spring.JavaT.meter.dto;

import com.spring.JavaT.common.UtilityType;
import com.spring.JavaT.common.validation.ValidationGroups;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Schema(description = """
        Install a meter on an existing customer. One customer may own many meters (water + electricity).""")
public class CreateMeterRequest {

    @Schema(description = "Existing customer ID — required; meter is always assigned to this customer",
            example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Customer ID is required — every meter must be assigned to a customer",
            groups = ValidationGroups.OnCreate.class)
    @Positive(message = "Customer ID must be a positive number", groups = ValidationGroups.OnCreate.class)
    private Long customerId;

    @NotBlank(groups = ValidationGroups.OnCreate.class)
    @Size(max = 50)
    @Schema(description = "Unique meter number", example = "WTR-002-KGL")
    private String meterNumber;

    @NotNull(groups = ValidationGroups.OnCreate.class)
    @Schema(description = "WATER or ELECTRICITY")
    private UtilityType meterType;

    @NotNull(groups = ValidationGroups.OnCreate.class)
    @PastOrPresent(groups = ValidationGroups.OnCreate.class)
    @Schema(description = "Date the meter was installed", example = "2025-06-01")
    private LocalDate installationDate;
}
