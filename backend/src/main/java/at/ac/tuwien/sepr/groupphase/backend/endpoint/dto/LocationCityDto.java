package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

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
    LocalDate startDate,
    LocalDate endDate,
    LocationType type,
    LocationCountryDto parent,
    List<LocationPlaceDto> children
) {
}
