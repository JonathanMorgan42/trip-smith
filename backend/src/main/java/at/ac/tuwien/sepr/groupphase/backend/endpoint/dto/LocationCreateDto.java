package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.entity.LocationType;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record LocationCreateDto(

    @NotNull(message = "Trip Id must not be null")
    Long tripId,

    @NotNull(message = "Latitude must not be null")
    double latitude,

    @NotNull(message = "Longitude must not be null")
    double longitude,

    String country,

    String city,

    String postalCode,

    String formattedAddress,

    String locationName,

    LocalDate startDate,

    LocalDate endDate,

    LocationType type
) {
}
