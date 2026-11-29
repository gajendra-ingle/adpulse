package com.adpulse.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank
        @Email
        @Size(max = 255)
        String email,

        @NotBlank
        @Size(min = 8, max = 72, message = "must be between 8 and 72 characters")
        @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).+$", message = "must contain an upper-case letter, a lower-case letter, a digit and a special character")
        String password,

        @NotBlank
        @Size(max = 150)
        String fullName

) {

    // Keeps the password out of logs and stack traces.
    @Override
    public String toString() {
        return "RegisterRequest[email=" + email + ", password=****, fullName=" + fullName + "]";
    }
}
