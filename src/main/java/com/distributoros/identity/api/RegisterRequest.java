package com.distributoros.identity.api;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.nio.charset.StandardCharsets;

@Schema(description = "Details required to register a business and its owner account")
public record RegisterRequest(
    @NotBlank
        @Size(max = 150)
        @Schema(
            description = "Name of the distributor business",
            example = "ABC Distributors",
            requiredMode = Schema.RequiredMode.REQUIRED)
        String businessName,
    @NotBlank
        @Size(max = 150)
        @Schema(
            description = "Full name of the business owner",
            example = "Jordan Lee",
            requiredMode = Schema.RequiredMode.REQUIRED)
        String ownerName,
    @NotBlank
        @Size(max = 150)
        @Email
        @Pattern(regexp = "^[!-~]+$")
        @Schema(
            description = "Unique owner email; normalized to lowercase for account identity",
            example = "jordan@example.com",
            requiredMode = Schema.RequiredMode.REQUIRED)
        String email,
    @NotBlank
        @Size(min = 8, max = 72)
        @Schema(
            description =
                "Owner's account password; at least 8 characters and at most 72 UTF-8 bytes",
            format = "password",
            minLength = 8,
            maxLength = 72,
            accessMode = Schema.AccessMode.WRITE_ONLY,
            requiredMode = Schema.RequiredMode.REQUIRED)
        String password) {

  @JsonIgnore
  @AssertTrue(message = "password must not exceed 72 UTF-8 bytes")
  public boolean isPasswordWithinBcryptLimit() {
    return password == null || password.getBytes(StandardCharsets.UTF_8).length <= 72;
  }

  @Override
  public String toString() {
    return "RegisterRequest[password=REDACTED]";
  }
}
