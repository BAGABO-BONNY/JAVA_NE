package com.spring.JavaT.reading.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Getter
@Builder
@Schema(description = "Meter reading record")
public class MeterReadingDto {
    private Long id;
    private Long meterId;
    private String meterNumber;
    private BigDecimal previousReading;
    private BigDecimal currentReading;
    private BigDecimal consumption;
    private LocalDate readingDate;
    private int readingMonth;
    private int readingYear;
    private String recordedByEmail;
    private Instant createdAt;
}
