package at.ac.tuwien.sepr.groupphase.backend.mapper;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.LocationCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.LocationDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Location;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface LocationMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "trip", ignore = true)
    Location locationCreateDtoToEntity(LocationCreateDto dto);

    @Mapping(target = "tripId", source = "trip.id")
    LocationDto entityToLocationDto(Location location);

    @Mapping(target = "trip", source = "trip")
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "city", ignore = true)
    @Mapping(target = "postalCode", ignore = true)
    @Mapping(target = "formattedAddress", ignore = true)
    @Mapping(target = "parent", ignore = true)
    @Mapping(target = "children", ignore = true)
    @Mapping(target = "country")
    @Mapping(target = "latitude")
    @Mapping(target = "longitude")
    @Mapping(target = "type", constant = "COUNTRY")
    Location locationToCountryLocation(Location location);

    @Mapping(target = "trip", source = "trip")
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "formattedAddress", ignore = true)
    @Mapping(target = "parent", ignore = true)
    @Mapping(target = "children", ignore = true)
    @Mapping(target = "city")
    @Mapping(target = "postalCode")
    @Mapping(target = "country")
    @Mapping(target = "latitude")
    @Mapping(target = "longitude")
    @Mapping(target = "type", constant = "CITY")
    Location locationToCityLocation(Location location);
}
