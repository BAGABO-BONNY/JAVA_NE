package com.spring.JavaT.customer.dto;

import com.spring.JavaT.common.EntityStatus;
import com.spring.JavaT.user.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

@Getter
@Builder
@Schema(description = "Customer profile")
public class CustomerDto {
    private Long id;
    private Long userId;
    private String firstName;
    private String lastName;
    private String fullName;
    private String nationalId;
    private String email;
    private String phoneNumber;
    private String address;
    @Schema(description = "Country calling code", example = "+250")
    private String countryCode;
    @Schema(description = "Full international phone", example = "+250788123456")
    private String fullPhone;
    private EntityStatus status;
    @Schema(description = "Linked login account role (CUSTOMER, OPERATOR, FINANCE, or null)")
    private Role userRole;
    private Instant createdAt;
}
