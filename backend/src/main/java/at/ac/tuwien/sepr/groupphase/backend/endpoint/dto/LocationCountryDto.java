package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.entity.LocationType;

import java.util.List;

public record LocationCountryDto(
    Long id,
    Long tripId,
    Double latitude,
    Double longitude,
    String country,
    LocationType type,
    List<LocationCityDto> children
) {
}
