package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.entity.LocationType;

import java.util.List;

public record LocationCityDto(
    Long id,
    Long tripId,
    Double latitude,
    Double longitude,
    String country,
    String city,
    String postalCode,
    LocationType type,
    LocationCountryDto parent,
    List<LocationAddressDto> children
) {
}
