package com.spring.JavaT.user.dto;

import com.spring.JavaT.common.validation.NoWhitespace;
import com.spring.JavaT.common.validation.PhoneConstants;
import com.spring.JavaT.common.validation.ValidPhoneFields;
import com.spring.JavaT.common.validation.ValidationGroups;
import com.spring.JavaT.common.validation.ValidationMessages;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * Request body for updating a user's own profile (PATCH /users/me).
 */
@Getter
@Setter
@ValidPhoneFields(required = false, groups = ValidationGroups.OnPatch.class)
@Schema(description = "Fields available for the user to update on their own profile")
public class UpdateProfileRequest {

    @Schema(description = "New first name", example = "Jane")
    @Size(min = 2, max = 50, message = "First name must be between 2 and 50 characters",
            groups = ValidationGroups.OnPatch.class)
    private String firstName;

    @Schema(description = "New last name", example = "Smith")
    @Size(min = 2, max = 50, message = "Last name must be between 2 and 50 characters",
            groups = ValidationGroups.OnPatch.class)
    private String lastName;

    @Schema(description = "New unique username", example = "janesmith")
    @Size(min = 3, max = 50, message = ValidationMessages.USERNAME_TOO_SHORT, groups = ValidationGroups.OnPatch.class)
    @NoWhitespace(groups = ValidationGroups.OnPatch.class)
    private String username;

    @Schema(description = "Country calling code — must be +250 (Rwanda)", example = "+250", defaultValue = "+250")
    private String countryCode = PhoneConstants.DEFAULT_COUNTRY_CODE;

    @Schema(description = "Local phone number (Rwanda: 9 digits starting with 7)", example = "788123456")
    private String phoneNumber;
}
