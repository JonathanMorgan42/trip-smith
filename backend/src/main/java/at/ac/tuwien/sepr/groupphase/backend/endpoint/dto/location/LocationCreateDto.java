package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.location;

import at.ac.tuwien.sepr.groupphase.backend.entity.LocationType;
import at.ac.tuwien.sepr.groupphase.backend.validation.trip.ValidDateRange;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.time.LocalDate;

@Builder
@ValidDateRange(startDate = "startDate", endDate = "endDate", message = "Start date must be before end date")
public record LocationCreateDto(
    @NotNull(message = "Latitude must not be null")
    double latitude,

    @NotNull(message = "Longitude must not be null")
    double longitude,

    String country,

    String city,

    String postalCode,

    String formattedAddress,

    String locationName,

    @NotNull(message = "Start date must not be null")
    @FutureOrPresent(message = "Start date must be in the present or future")
    LocalDate startDate,

    @NotNull(message = "End date must not be null")
    LocalDate endDate,

    @Enumerated(EnumType.STRING)
    @NotNull
    LocationType type
) {
}
