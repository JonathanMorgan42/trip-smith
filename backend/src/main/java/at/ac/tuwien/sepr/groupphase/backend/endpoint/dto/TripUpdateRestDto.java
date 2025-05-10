package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import java.time.LocalDate;

public record TripUpdateRestDto (
    String name,
    LocalDate startDate,
    LocalDate endDate
) {
}
