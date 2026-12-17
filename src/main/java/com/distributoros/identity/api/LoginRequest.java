package com.distributoros.identity.api;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Credentials required to authenticate a user")
public record LoginRequest(

        @NotBlank
        @Size(max = 150)
        @Email
        @Pattern(regexp = "^[!-~]+$")
        @Schema(
                description = "Registered email address",
                example = "jordan@example.com",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        String email,

        @NotBlank
        @Size(min = 8, max = 72)
        @Schema(
                description = "Account password",
                format = "password",
                accessMode = Schema.AccessMode.WRITE_ONLY,
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        String password

) {

    @Override
    public String toString() {
        return "LoginRequest[email=" + email + ", password=REDACTED]";
    }
}
