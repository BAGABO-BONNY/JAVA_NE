package com.spring.JavaT.meter.dto;

import com.spring.JavaT.common.EntityStatus;
import com.spring.JavaT.common.UtilityType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Getter
@Builder
@Schema(description = "Utility meter")
public class MeterDto {
    private Long id;
    private Long customerId;
    private String customerName;
    private String meterNumber;
    private UtilityType meterType;
    private LocalDate installationDate;
    private BigDecimal lastReadingValue;
    private EntityStatus status;
    private Instant createdAt;
}
