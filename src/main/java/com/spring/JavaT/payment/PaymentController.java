package com.spring.JavaT.payment;

import com.spring.JavaT.common.ApiResponse;
import com.spring.JavaT.common.ResponseBuilder;
import com.spring.JavaT.common.validation.ValidationGroups;
import com.spring.JavaT.payment.dto.PaymentDto;
import com.spring.JavaT.payment.dto.RecordPaymentRequest;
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
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
@Tag(name = "Payments", description = """
        Task 5: Record customer payments against a bill reference. Supports partial and full payments.
        Outstanding balance updates automatically; bill status becomes PAID when balance reaches zero.""")
@SecurityRequirement(name = "bearerAuth")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','FINANCE')")
    @Operation(summary = "Record payment — ADMIN/FINANCE (Task 5)",
            description = """
                    Required: billId (bill reference), amount, paymentMethod, paymentDate.
                    Supports partial payments until outstanding balance is zero, then bill → PAID.""")
    public ResponseEntity<ApiResponse<PaymentDto>> record(
            @Validated(ValidationGroups.OnCreate.class) @RequestBody RecordPaymentRequest body,
            HttpServletRequest request) {
        PaymentDto dto = paymentService.record(body, SecurityUtils.currentUserEmail());
        return ResponseBuilder.created(dto, "Payment recorded", request);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','FINANCE')")
    @Operation(summary = "List all payments")
    public ResponseEntity<ApiResponse<List<PaymentDto>>> list(HttpServletRequest request) {
        return ResponseBuilder.ok(paymentService.getAll(), "Payments retrieved", request);
    }

    @GetMapping("/bill/{billId}")
    @PreAuthorize("hasAnyRole('ADMIN','FINANCE','CUSTOMER')")
    @Operation(summary = "Payment history for a bill")
    public ResponseEntity<ApiResponse<List<PaymentDto>>> byBill(
            @PathVariable Long billId, HttpServletRequest request) {
        return ResponseBuilder.ok(paymentService.getByBillId(billId), "Payments retrieved", request);
    }
}
