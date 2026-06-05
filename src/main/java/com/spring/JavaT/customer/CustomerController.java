package com.spring.JavaT.customer;

import com.spring.JavaT.common.ResponseBuilder;
import com.spring.JavaT.common.validation.ValidationGroups;
import com.spring.JavaT.customer.dto.CreateCustomerRequest;
import com.spring.JavaT.customer.dto.CustomerDto;
import com.spring.JavaT.customer.dto.UpdateCustomerRequest;
import com.spring.JavaT.common.ApiResponse;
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
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
@Tag(name = "Customer Management", description = "Task 2: Customers with national ID, email, phone, address, status. Duplicate registration prevented. Inactive customers cannot receive bills.")
@SecurityRequirement(name = "bearerAuth")
public class CustomerController {

    private final CustomerService customerService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Register a new customer — ADMIN only")
    public ResponseEntity<ApiResponse<CustomerDto>> create(
            @Validated(ValidationGroups.OnCreate.class) @RequestBody CreateCustomerRequest body,
            HttpServletRequest request) {
        return ResponseBuilder.created(customerService.create(body), "Customer created", request);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "List all customers — ADMIN only")
    public ResponseEntity<ApiResponse<List<CustomerDto>>> list(HttpServletRequest request) {
        return ResponseBuilder.ok(customerService.getAll(), "Customers retrieved", request);
    }

    @GetMapping("/registered")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "List customers with portal accounts — ADMIN only",
            description = "Shows registered users linked to customer profiles. Use with PATCH /users/{id}/promote to assign OPERATOR or FINANCE.")
    public ResponseEntity<ApiResponse<List<CustomerDto>>> registeredCustomers(HttpServletRequest request) {
        return ResponseBuilder.ok(customerService.getRegisteredCustomers(), "Registered customers retrieved", request);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get customer by ID — ADMIN only")
    public ResponseEntity<ApiResponse<CustomerDto>> getById(@PathVariable Long id, HttpServletRequest request) {
        return ResponseBuilder.ok(customerService.getById(id), "Customer retrieved", request);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update customer details — ADMIN only")
    public ResponseEntity<ApiResponse<CustomerDto>> update(
            @PathVariable Long id,
            @Validated(ValidationGroups.OnPatch.class) @RequestBody UpdateCustomerRequest body,
            HttpServletRequest request) {
        return ResponseBuilder.ok(customerService.update(id, body), "Customer updated", request);
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Get own customer profile — CUSTOMER")
    public ResponseEntity<ApiResponse<CustomerDto>> getMyProfile(
            @AuthenticationPrincipal UserDetails principal, HttpServletRequest request) {
        return ResponseBuilder.ok(customerService.getByUserEmail(principal.getUsername()), "Profile retrieved", request);
    }

    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Deactivate customer — ADMIN only")
    public ResponseEntity<ApiResponse<CustomerDto>> deactivate(@PathVariable Long id, HttpServletRequest request) {
        return ResponseBuilder.ok(customerService.deactivate(id), "Customer deactivated", request);
    }

    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Activate customer — ADMIN only")
    public ResponseEntity<ApiResponse<CustomerDto>> activate(@PathVariable Long id, HttpServletRequest request) {
        return ResponseBuilder.ok(customerService.activate(id), "Customer activated", request);
    }
}
