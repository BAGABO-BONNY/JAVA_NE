package com.spring.JavaT.user.dto;

import com.spring.JavaT.common.EntityStatus;
import com.spring.JavaT.user.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

/**
 * Safe read-only projection of a {@link com.spring.JavaT.user.User}.
 *
 * <p>Never exposes the password hash or internal audit fields.
 * Used as the response body for all user-facing and admin endpoints.
 *
 * <p>Instances are produced by {@link com.spring.JavaT.user.UserMapper#toDto(com.spring.JavaT.user.User)}.
 */
@Getter
@Builder
@Schema(description = "User profile data")
public class UserDto {

    @Schema(description = "User ID", example = "1")
    private final Long id;

    @Schema(description = "First name", example = "John")
    private final String firstName;

    @Schema(description = "Last name", example = "Doe")
    private final String lastName;

    @Schema(description = "Full name (first + last)", example = "John Doe")
    private final String fullName;

    @Schema(description = "Unique username", example = "johndoe")
    private final String username;

    @Schema(description = "Email address", example = "john.doe@example.com")
    private final String email;

    @Schema(description = "Assigned role", example = "CUSTOMER")
    private final Role role;

    @Schema(description = "Phone number", example = "788123456")
    private final String phoneNumber;

    @Schema(description = "Country calling code", example = "+250")
    private final String countryCode;

    @Schema(description = "Full international phone", example = "+250788123456")
    private final String fullPhone;

    @Schema(description = "Account lifecycle status", example = "ACTIVE")
    private final EntityStatus status;

    @Schema(description = "UTC timestamp of account creation")
    private final Instant createdAt;

    @Schema(description = "UTC timestamp of last update")
    private final Instant updatedAt;
}
