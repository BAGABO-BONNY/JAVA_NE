package com.spring.JavaT.customer.dto;

import com.spring.JavaT.common.validation.PhoneConstants;
import com.spring.JavaT.common.validation.ValidNationalId;
import com.spring.JavaT.common.validation.ValidPhoneFields;
import com.spring.JavaT.common.validation.ValidationGroups;
import com.spring.JavaT.common.validation.ValidationMessages;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@ValidPhoneFields(groups = ValidationGroups.OnCreate.class)
@Schema(description = "Create customer request — Task 2")
public class CreateCustomerRequest {

    @NotBlank(groups = ValidationGroups.OnCreate.class)
    @Size(max = 50)
    private String firstName;

    @NotBlank(groups = ValidationGroups.OnCreate.class)
    @Size(max = 50)
    private String lastName;

    @NotBlank(message = ValidationMessages.NATIONAL_ID_REQUIRED, groups = ValidationGroups.OnCreate.class)
    @ValidNationalId(groups = ValidationGroups.OnCreate.class)
    @Schema(description = "National ID — exactly 16 digits", example = "1199880012345678")
    private String nationalId;

    @NotBlank(groups = ValidationGroups.OnCreate.class)
    @Email
    private String email;

    @Schema(description = "Country calling code — must be +250 (Rwanda)", example = "+250", defaultValue = "+250")
    private String countryCode = PhoneConstants.DEFAULT_COUNTRY_CODE;

    @Schema(description = "Local phone number (Rwanda: 9 digits starting with 7)", example = "788123456")
    @NotBlank(groups = ValidationGroups.OnCreate.class)
    private String phoneNumber;

    @NotBlank(groups = ValidationGroups.OnCreate.class)
    @Size(max = 255)
    private String address;
}
