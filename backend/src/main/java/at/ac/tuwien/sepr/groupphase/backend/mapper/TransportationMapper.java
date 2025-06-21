package at.ac.tuwien.sepr.groupphase.backend.mapper;


import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.location.LocationCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.note.NoteDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.transportation.TransportationCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.transportation.TransportationDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Location;
import at.ac.tuwien.sepr.groupphase.backend.entity.Note;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.transportation.TransportationUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Transportation;
import at.ac.tuwien.sepr.groupphase.backend.entity.Trip;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface TransportationMapper {

    @AfterMapping
    default void initNote(@MappingTarget Location location, LocationCreateDto dto) {
        if (location.getNote() == null) {
            location.setNote(new Note());
        }
    }

    @Mapping(target = "tripId", source = "trip.id")
    @Mapping(target = "cityId", source = "city.id")
    TransportationDto entityToTransportationDto(Transportation transportation);


    @Mapping(target = "id", ignore = true)
    @Mapping(target = "trip", ignore = true)
    @Mapping(target = "encodedPolyline", ignore = true)
    @Mapping(target = "distanceMeters", ignore = true)
    @Mapping(target = "durationSeconds", ignore = true)
    Transportation transportationCreateDtoToEntity(TransportationCreateDto transportationCreateDto);

    @Mapping(source = "note.id", target = "id")
    @Mapping(source = "note.content", target = "content")

    NoteDto toNoteDtoFromTransportation(Transportation transportation);
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "trip", ignore = true)
    @Mapping(target = "encodedPolyline", ignore = true)
    @Mapping(target = "distanceMeters", ignore = true)
    @Mapping(target = "durationSeconds", ignore = true)
    Transportation transportationUpdateDtoToEntity(TransportationUpdateDto transportationUpdateDto);

}
