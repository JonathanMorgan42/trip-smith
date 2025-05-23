package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.location;

import at.ac.tuwien.sepr.groupphase.backend.entity.LocationType;

import java.time.LocalDate;
import java.util.List;

public record LocationCountryDto(
    Long id,
    Long tripId,
    Double latitude,
    Double longitude,
    String country,
    LocalDate startDate,
    LocalDate endDate,
    LocationType type,
    List<LocationCityDto> children
) {
}
