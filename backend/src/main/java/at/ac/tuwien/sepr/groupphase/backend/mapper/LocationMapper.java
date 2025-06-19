package at.ac.tuwien.sepr.groupphase.backend.mapper;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.location.LocationCityDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.location.LocationCountryDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.location.LocationCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.location.LocationDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.location.LocationUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.note.NoteDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Location;
import at.ac.tuwien.sepr.groupphase.backend.entity.Note;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.time.LocalDate;

@Mapper(componentModel = "spring")
public interface LocationMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "trip", ignore = true)
    Location locationCreateDtoToEntity(LocationCreateDto dto);

    @AfterMapping
    default void initNote(@MappingTarget Location location, LocationCreateDto dto) {
        if (location.getNote() == null) {
            location.setNote(new Note());
        }
    }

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
    @Mapping(target = "note", ignore = true)
    Location locationToCountryLocation(Location location);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "city", ignore = true)
    @Mapping(target = "postalCode", ignore = true)
    @Mapping(target = "formattedAddress", ignore = true)
    @Mapping(target = "locationName", ignore = true)
    @Mapping(target = "startDate", source = "startDate")
    @Mapping(target = "endDate", source = "endDate")
    @Mapping(target = "parent", ignore = true)
    @Mapping(target = "children", ignore = true)
    @Mapping(target = "type", constant = "COUNTRY")
    @Mapping(target = "note", ignore = true)
    Location locationToCustomCountryLocation(Location location, LocalDate startDate, LocalDate endDate);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "formattedAddress", ignore = true)
    @Mapping(target = "locationName", ignore = true)
    @Mapping(target = "parent", ignore = true)
    @Mapping(target = "children", ignore = true)
    @Mapping(target = "type", constant = "CITY")
    @Mapping(target = "note", ignore = true)
    Location locationToCityLocation(Location location);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "formattedAddress", ignore = true)
    @Mapping(target = "locationName", ignore = true)
    @Mapping(target = "startDate", source = "startDate")
    @Mapping(target = "endDate", source = "endDate")
    @Mapping(target = "parent", ignore = true)
    @Mapping(target = "children", ignore = true)
    @Mapping(target = "type", constant = "CITY")
    @Mapping(target = "note", ignore = true)
    Location locationToCustomCityLocation(Location location, LocalDate startDate, LocalDate endDate);

    @Mapping(source = "note.id", target = "id")
    @Mapping(source = "note.content", target = "content")
    NoteDto toNoteDtoFromLocation(Location location);

    @Mapping(target = "tripId", source = "trip.id")
    LocationCountryDto entityToLocationCountryDto(Location location);

    @Mapping(target = "tripId", source = "trip.id")
    LocationCityDto entityToLocationCityDto(Location location);
    
    void updateLocationFromUpdateDto(LocationUpdateDto locationUpdateDto, @MappingTarget Location location);
}
