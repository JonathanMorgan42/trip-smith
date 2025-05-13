package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record TripCreateDto( // TODO: add validation that end date must be after start date, in Dto with annotations

    @NotBlank(message = "Trip name must not be empty")
    @Size(max = 100, message = "Trip name must not exceed 100 characters")
    String name,

    @NotNull(message = "Start date must not be null")
    @FutureOrPresent(message = "Start date must be today or in the future")
    LocalDate startDate,

    @NotNull(message = "End date must not be null")
    @FutureOrPresent(message = "End date must be today or in the future")
    LocalDate endDate
) {
}
