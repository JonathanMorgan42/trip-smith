package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.trip;

import at.ac.tuwien.sepr.groupphase.backend.validation.trip.ValidDateRange;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

@ValidDateRange(startDate = "startDate", endDate = "endDate", message = "Start date must be before end date")
public record TripUpdateDto(
    @NotNull(message = "ID cannot be null")
    Long id,

    @NotBlank(message = "Trip name must not be empty")
    @NotNull(message = "Trip name must not be null")
    @Size(max = 100, message = "Trip name must not exceed 100 characters")
    String name,

    @NotNull(message = "Start date must not be null")
    @FutureOrPresent(message = "Start date must be today or in the future")
    LocalDate startDate,

    @NotNull(message = "End date must not be null")
    LocalDate endDate
) {
}
