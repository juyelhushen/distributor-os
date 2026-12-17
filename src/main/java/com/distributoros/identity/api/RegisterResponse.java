package com.distributoros.identity.api;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.UUID;

@Schema(description = "Identifiers for the records created by business registration")
public record RegisterResponse(
    @Schema(
            description = "Identifier of the newly created business",
            example = "550e8400-e29b-41d4-a716-446655440001")
        UUID businessId,
    @Schema(
            description = "Identifier of the global owner account",
            example = "550e8400-e29b-41d4-a716-446655440002")
        UUID userId,
    @Schema(
            description = "Identifier of the owner's active business membership",
            example = "550e8400-e29b-41d4-a716-446655440003")
        UUID membershipId) {}
