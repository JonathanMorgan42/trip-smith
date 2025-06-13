package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.location;

import at.ac.tuwien.sepr.groupphase.backend.entity.LocationType;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Builder
public record LocationUpdateDto(
    String locationName,

    @NotNull(message = "Start date must no be null")
    LocalDate startDate,

    @NotNull(message = "End date must not be null")
    LocalDate endDate,

    @NotNull(message = "Latitude must not be null")
    double latitude,

    @NotNull(message = "Longitude must not be null")
    double longitude,

    String country,

    String city,

    String postalCode,

    String formattedAddress,

    @Enumerated(EnumType.STRING)
    @NotNull(message = "The type of location must not be null. It needs to be of 'COUNTRY', 'CITY' or 'PLACE'")
    LocationType type
) {
}
