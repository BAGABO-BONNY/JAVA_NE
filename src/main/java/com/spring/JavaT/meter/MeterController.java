package com.spring.JavaT.meter;

import com.spring.JavaT.common.ApiResponse;
import com.spring.JavaT.common.ResponseBuilder;
import com.spring.JavaT.common.validation.ValidationGroups;
import com.spring.JavaT.customer.CustomerService;
import com.spring.JavaT.meter.dto.CreateMeterRequest;
import com.spring.JavaT.meter.dto.MeterDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/meters")
@RequiredArgsConstructor
@Tag(name = "Meter Management", description = "Task 2: Meters (unique number, Water/Electricity, installation date, ACTIVE/INACTIVE). One customer may have many meters.")
@SecurityRequirement(name = "bearerAuth")
public class MeterController {

    private final MeterService meterService;
    private final CustomerService customerService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','OPERATOR')")
    @Operation(summary = "Install a new meter on a customer — ADMIN/OPERATOR",
            description = """
                    Assigns the meter to an existing customer (customerId required).
                    One customer may own many meters. Returns 404 if customer does not exist.""")
    public ResponseEntity<ApiResponse<MeterDto>> create(
            @Validated(ValidationGroups.OnCreate.class) @RequestBody CreateMeterRequest body,
            HttpServletRequest request) {
        return ResponseBuilder.created(meterService.create(body), "Meter created", request);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','OPERATOR','FINANCE')")
    @Operation(summary = "List all meters")
    public ResponseEntity<ApiResponse<List<MeterDto>>> list(HttpServletRequest request) {
        return ResponseBuilder.ok(meterService.getAll(), "Meters retrieved", request);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','OPERATOR','FINANCE','CUSTOMER')")
    @Operation(summary = "Get meter by ID")
    public ResponseEntity<ApiResponse<MeterDto>> getById(@PathVariable Long id, HttpServletRequest request) {
        return ResponseBuilder.ok(meterService.getById(id), "Meter retrieved", request);
    }

    @GetMapping("/customer/{customerId}")
    @PreAuthorize("hasAnyRole('ADMIN','OPERATOR','FINANCE')")
    @Operation(summary = "List meters for a customer")
    public ResponseEntity<ApiResponse<List<MeterDto>>> byCustomer(
            @PathVariable Long customerId, HttpServletRequest request) {
        return ResponseBuilder.ok(meterService.getByCustomerId(customerId), "Meters retrieved", request);
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "List own meters — CUSTOMER")
    public ResponseEntity<ApiResponse<List<MeterDto>>> myMeters(
            @AuthenticationPrincipal UserDetails principal, HttpServletRequest request) {
        var customer = customerService.findByUserEmailOrThrow(principal.getUsername());
        return ResponseBuilder.ok(meterService.getByCustomerId(customer.getId()), "Meters retrieved", request);
    }

    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Set meter status to INACTIVE — ADMIN only")
    public ResponseEntity<ApiResponse<MeterDto>> deactivate(@PathVariable Long id, HttpServletRequest request) {
        return ResponseBuilder.ok(meterService.deactivate(id), "Meter deactivated", request);
    }

    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Set meter status to ACTIVE — ADMIN only")
    public ResponseEntity<ApiResponse<MeterDto>> activate(@PathVariable Long id, HttpServletRequest request) {
        return ResponseBuilder.ok(meterService.activate(id), "Meter activated", request);
    }
}
