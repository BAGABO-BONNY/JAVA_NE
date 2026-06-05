package com.spring.JavaT.reading;

import com.spring.JavaT.common.ApiResponse;
import com.spring.JavaT.common.ResponseBuilder;
import com.spring.JavaT.common.validation.ValidationGroups;
import com.spring.JavaT.reading.dto.CaptureReadingRequest;
import com.spring.JavaT.reading.dto.MeterReadingDto;
import com.spring.JavaT.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/meter-readings")
@RequiredArgsConstructor
@Tag(name = "Meter Readings", description = """
        Task 3: Operator captures readings. Rules: active meter, current > previous,
        one reading per meter/month/year, previous must match meter last value.""")
@SecurityRequirement(name = "bearerAuth")
public class MeterReadingController {

    private final MeterReadingService readingService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','OPERATOR')")
    @Operation(summary = "Capture meter reading — ADMIN/OPERATOR (Task 3)",
            description = """
                    Required: meterId, previousReading, currentReading, readingDate.
                    Rules: current > previous; one reading per meter/month/year; meter must be ACTIVE;
                    previousReading must match meter's last recorded value.""")
    public ResponseEntity<ApiResponse<MeterReadingDto>> capture(
            @Validated(ValidationGroups.OnCreate.class) @RequestBody CaptureReadingRequest body,
            HttpServletRequest request) {
        MeterReadingDto dto = readingService.capture(body, SecurityUtils.currentUserEmail());
        return ResponseBuilder.created(dto, "Reading captured", request);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','OPERATOR','FINANCE')")
    @Operation(summary = "List all meter readings")
    public ResponseEntity<ApiResponse<List<MeterReadingDto>>> list(HttpServletRequest request) {
        return ResponseBuilder.ok(readingService.getAll(), "Readings retrieved", request);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','OPERATOR','FINANCE')")
    @Operation(summary = "Get reading by ID")
    public ResponseEntity<ApiResponse<MeterReadingDto>> getById(@PathVariable Long id, HttpServletRequest request) {
        return ResponseBuilder.ok(readingService.getById(id), "Reading retrieved", request);
    }
}
