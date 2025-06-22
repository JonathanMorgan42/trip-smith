package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.location;

import at.ac.tuwien.sepr.groupphase.backend.entity.LocationType;

import java.time.LocalDate;
import java.util.List;

public record LocationCityDto(
    Long id,
    Long tripId,
    Double latitude,
    Double longitude,
    String country,
    String city,
    String postalCode,
    // City also has an address so we can pack a place into here too.
    String locationName,
    String formattedAddress,
    LocalDate startDate,
    LocalDate endDate,
    LocationType type,
    List<LocationPlaceDto> children
) {
}
