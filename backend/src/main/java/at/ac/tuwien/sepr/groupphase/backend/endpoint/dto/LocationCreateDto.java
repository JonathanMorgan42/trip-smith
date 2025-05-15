package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.entity.LocationType;
import jakarta.validation.constraints.NotNull;

public record LocationCreateDto(

    @NotNull(message = "Trip Id must not be null")
    Long tripId,

    @NotNull(message = "Latitude must not be null")
    double latitude,

    @NotNull(message = "Longitude must not be null")
    double longitude,

    @NotNull(message = "Country must not be null")
    String country,

    String city,

    String postalCode,

    String formattedAddress,

    LocationType type
) {
}
