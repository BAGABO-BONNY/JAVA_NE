package com.spring.JavaT.customer.dto;

import com.spring.JavaT.common.EntityStatus;
import com.spring.JavaT.common.validation.PhoneConstants;
import com.spring.JavaT.common.validation.ValidPhoneFields;
import com.spring.JavaT.common.validation.ValidationGroups;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@ValidPhoneFields(required = false, groups = ValidationGroups.OnPatch.class)
@Schema(description = "Update customer details — ADMIN only")
public class UpdateCustomerRequest {

    @Size(max = 50, groups = ValidationGroups.OnPatch.class)
    private String firstName;

    @Size(max = 50, groups = ValidationGroups.OnPatch.class)
    private String lastName;

    @Schema(description = "Country calling code", example = "+250")
    private String countryCode;

    @Schema(description = "Local phone number", example = "788123456")
    private String phoneNumber;

    @Size(max = 255, groups = ValidationGroups.OnPatch.class)
    private String address;

    @Schema(description = "ACTIVE or INACTIVE")
    private EntityStatus status;
}
