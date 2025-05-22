package at.ac.tuwien.sepr.groupphase.backend.mapper;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.LocationCityDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.LocationCountryDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.LocationCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.LocationDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.LocationUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NoteDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Location;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface LocationMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "trip", ignore = true)
    Location locationCreateDtoToEntity(LocationCreateDto dto);

    @Mapping(target = "tripId", source = "trip.id")
    LocationDto entityToLocationDto(Location location);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "city", ignore = true)
    @Mapping(target = "postalCode", ignore = true)
    @Mapping(target = "formattedAddress", ignore = true)
    @Mapping(target = "locationName", ignore = true)
    @Mapping(target = "parent", ignore = true)
    @Mapping(target = "children", ignore = true)
    @Mapping(target = "type", constant = "COUNTRY")
    Location locationToCountryLocation(Location location);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "formattedAddress", ignore = true)
    @Mapping(target = "locationName", ignore = true)
    @Mapping(target = "parent", ignore = true)
    @Mapping(target = "children", ignore = true)
    @Mapping(target = "type", constant = "CITY")
    Location locationToCityLocation(Location location);

    @Mapping(target = "content", source = "note")
    NoteDto toNoteDtoFromLocation(Location location);

    @Mapping(target = "note", source = "content")
    void updateLocationWithNote(NoteDto noteDto, @MappingTarget Location trip);

    @Mapping(target = "tripId", source = "trip.id")
    LocationCountryDto entityToLocationCountryDto(Location location);

    @Mapping(target = "tripId", source = "trip.id")
    LocationCityDto entityToLocationCityDto(Location location);

    Location updateDtoToLocation(LocationUpdateDto locationUpdateDto);
}
