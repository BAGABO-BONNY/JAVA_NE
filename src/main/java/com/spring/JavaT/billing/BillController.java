package com.spring.JavaT.billing;

import com.spring.JavaT.common.ApiResponse;
import com.spring.JavaT.common.ResponseBuilder;
import com.spring.JavaT.billing.dto.BillDto;
import com.spring.JavaT.billing.dto.GenerateBillRequest;
import com.spring.JavaT.customer.CustomerService;
import com.spring.JavaT.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/bills")
@RequiredArgsConstructor
@Tag(name = "Billing", description = """
        Task 4/5: Generate bills from meter readings (tariff applied automatically).
        On insert, PostgreSQL trigger creates notification + email is dispatched.""")
@SecurityRequirement(name = "bearerAuth")
public class BillController {

    private final BillService billService;
    private final CustomerService customerService;

    @PostMapping("/generate")
    @PreAuthorize("hasAnyRole('ADMIN','FINANCE')")
    @Operation(summary = "Generate bill from meter reading — ADMIN/FINANCE")
    public ResponseEntity<ApiResponse<BillDto>> generate(
            @Valid @RequestBody GenerateBillRequest body, HttpServletRequest request) {
        return ResponseBuilder.created(billService.generate(body), "Bill generated", request);
    }

    @PatchMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN','FINANCE')")
    @Operation(summary = "Approve bill — ADMIN/FINANCE")
    public ResponseEntity<ApiResponse<BillDto>> approve(@PathVariable Long id, HttpServletRequest request) {
        return ResponseBuilder.ok(billService.approve(id, SecurityUtils.currentUserEmail()), "Bill approved", request);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','FINANCE')")
    @Operation(summary = "List all bills")
    public ResponseEntity<ApiResponse<List<BillDto>>> list(HttpServletRequest request) {
        return ResponseBuilder.ok(billService.getAll(), "Bills retrieved", request);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','FINANCE','CUSTOMER')")
    @Operation(summary = "Get bill by ID")
    public ResponseEntity<ApiResponse<BillDto>> getById(@PathVariable Long id, HttpServletRequest request) {
        return ResponseBuilder.ok(billService.getById(id), "Bill retrieved", request);
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "List own bills — CUSTOMER")
    public ResponseEntity<ApiResponse<List<BillDto>>> myBills(
            @AuthenticationPrincipal UserDetails principal, HttpServletRequest request) {
        var customer = customerService.findByUserEmailOrThrow(principal.getUsername());
        return ResponseBuilder.ok(billService.getByCustomerId(customer.getId()), "Bills retrieved", request);
    }
}
