package com.spring.JavaT.tariff;

import com.spring.JavaT.common.ApiResponse;
import com.spring.JavaT.common.ResponseBuilder;
import com.spring.JavaT.common.UtilityType;
import com.spring.JavaT.common.validation.ValidationGroups;
import com.spring.JavaT.tariff.dto.CreateTariffRequest;
import com.spring.JavaT.tariff.dto.TariffDto;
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
@RequestMapping("/api/v1/tariffs")
@RequiredArgsConstructor
@Tag(name = "Tariff Configuration", description = """
        Task 4: ADMIN configures flat/tiered consumption tariffs, fixed charges, VAT, and penalties.
        Tariffs are versioned; new versions apply only to future billing cycles (by effectiveFrom date).""")
@SecurityRequirement(name = "bearerAuth")
public class TariffController {

    private final TariffService tariffService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create new tariff version — ADMIN (Task 4)",
            description = """
                    Creates version N+1 for the utility type. Previous version effectiveTo is set to
                    effectiveFrom - 1 day. Bills use the tariff active on the meter reading date.""")
    public ResponseEntity<ApiResponse<TariffDto>> create(
            @Validated(ValidationGroups.OnCreate.class) @RequestBody CreateTariffRequest body,
            HttpServletRequest request) {
        return ResponseBuilder.created(tariffService.create(body), "Tariff version created", request);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','FINANCE')")
    @Operation(summary = "List all tariff versions")
    public ResponseEntity<ApiResponse<List<TariffDto>>> list(HttpServletRequest request) {
        return ResponseBuilder.ok(tariffService.getAll(), "Tariffs retrieved", request);
    }

    @GetMapping("/utility/{utilityType}")
    @PreAuthorize("hasAnyRole('ADMIN','FINANCE')")
    @Operation(summary = "List tariff versions for a utility type (newest first)")
    public ResponseEntity<ApiResponse<List<TariffDto>>> byUtility(
            @PathVariable UtilityType utilityType, HttpServletRequest request) {
        return ResponseBuilder.ok(tariffService.getByUtilityType(utilityType), "Tariffs retrieved", request);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','FINANCE')")
    @Operation(summary = "Get tariff version by ID")
    public ResponseEntity<ApiResponse<TariffDto>> getById(@PathVariable Long id, HttpServletRequest request) {
        return ResponseBuilder.ok(tariffService.getById(id), "Tariff retrieved", request);
    }
}
