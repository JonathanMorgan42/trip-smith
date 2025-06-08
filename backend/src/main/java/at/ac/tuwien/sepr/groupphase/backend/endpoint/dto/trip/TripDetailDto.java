package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.trip;

import java.time.LocalDate;

public record TripDetailDto(
    Long id,
    String name,
    LocalDate startDate,
    LocalDate endDate,
    String ownerName,
    Boolean isOwner
) {
}