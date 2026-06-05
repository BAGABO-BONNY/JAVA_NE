package com.spring.JavaT.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@Schema(description = "Registration result — verify email before logging in")
public class RegisterResponse {

    @Schema(example = "marie@email.com")
    private String email;

    @Schema(example = "CUSTOMER")
    private String role;

    @Schema(description = "Account status until email is verified", example = "PENDING")
    private String status;

    @Schema(description = "Instructions for the user")
    private String message;
}
