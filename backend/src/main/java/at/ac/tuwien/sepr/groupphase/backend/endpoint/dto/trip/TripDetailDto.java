package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.trip;

import lombok.Builder;

import java.time.LocalDate;

@Builder
public record TripDetailDto(
    Long id,
    String name,
    LocalDate startDate,
    LocalDate endDate,
    String ownerName,
    Boolean isOwner
) {
}