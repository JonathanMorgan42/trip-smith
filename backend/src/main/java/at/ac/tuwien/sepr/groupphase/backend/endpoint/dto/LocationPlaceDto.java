package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.entity.LocationType;

import java.time.LocalDate;

public record LocationPlaceDto(
    Long id,
    Long tripId,
    Double latitude,
    Double longitude,
    String country,
    String city,
    String postalCode,
    String formattedAddress,
    LocalDate startDate,
    LocalDate endDate,
    LocationType type,
    LocationCityDto parent
) {
}
