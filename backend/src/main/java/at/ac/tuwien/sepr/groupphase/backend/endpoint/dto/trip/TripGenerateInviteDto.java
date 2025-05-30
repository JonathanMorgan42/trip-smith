package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.trip;

import jakarta.validation.constraints.NotNull;

public record TripGenerateInviteDto(
    @NotNull
    Boolean force
) {
}
