package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.validation.trip.ValidDateRange;

import java.time.LocalDate;

@ValidDateRange(startDate = "startDate", endDate = "endDate")
public record TripDetailDto(
    Long id,
    String name,
    LocalDate startDate,
    LocalDate endDate,
    String ownerName
) {
}