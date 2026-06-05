package com.spring.JavaT.user.dto;

import com.spring.JavaT.common.validation.ValidEnum;
import com.spring.JavaT.user.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * Admin staff onboarding after public registration (CUSTOMER → OPERATOR/FINANCE, or demote staff → CUSTOMER).
 * Enforces workflow rules — use {@link UpdateRoleRequest} via PATCH /role for direct overrides.
 */
@Getter
@Setter
@Schema(description = "Promote or reassign user role — ADMIN only")
public class PromoteStaffRequest {

    @Schema(description = "New role: OPERATOR, FINANCE, or CUSTOMER",
            example = "OPERATOR",
            allowableValues = {"OPERATOR", "FINANCE", "CUSTOMER"})
    @NotNull(message = "Role is required")
    @ValidEnum(enumClass = Role.class, message = "Invalid role. Accepted values: OPERATOR, FINANCE, CUSTOMER")
    private String role;
}
