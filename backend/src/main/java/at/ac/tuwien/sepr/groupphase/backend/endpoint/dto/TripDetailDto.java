package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import java.time.LocalDate;

public record TripDetailDto(

    Long id,
    String name,
    LocalDate startDate,
    LocalDate endDate,
    String ownerName) {
}