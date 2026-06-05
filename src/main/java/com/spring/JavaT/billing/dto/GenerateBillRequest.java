package com.spring.JavaT.billing.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "Generate bill from meter reading")
public class GenerateBillRequest {

    @NotNull
    private Long meterReadingId;

    private boolean applyPenalty;
}
