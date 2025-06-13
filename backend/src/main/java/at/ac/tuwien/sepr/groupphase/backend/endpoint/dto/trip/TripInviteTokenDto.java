package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.trip;

import java.time.LocalDateTime;

public record TripInviteTokenDto(
    String token,
    LocalDateTime validUntil
) {
}
