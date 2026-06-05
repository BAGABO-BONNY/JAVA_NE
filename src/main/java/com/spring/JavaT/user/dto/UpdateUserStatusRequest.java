package com.spring.JavaT.user.dto;

import com.spring.JavaT.common.EntityStatus;
import com.spring.JavaT.common.validation.ValidEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * Admin sets user account status to ACTIVE or INACTIVE.
 */
@Getter
@Setter
@Schema(description = "Update user account status — ADMIN only")
public class UpdateUserStatusRequest {

    @Schema(description = "ACTIVE or INACTIVE", example = "INACTIVE",
            allowableValues = {"ACTIVE", "INACTIVE"})
    @NotNull(message = "Status is required")
    @ValidEnum(enumClass = EntityStatus.class, message = "Status must be ACTIVE or INACTIVE")
    private String status;
}
