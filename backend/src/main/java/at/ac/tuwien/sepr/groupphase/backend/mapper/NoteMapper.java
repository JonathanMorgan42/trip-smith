package at.ac.tuwien.sepr.groupphase.backend.mapper;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NoteCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NoteDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Trip;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface NoteMapper {
    @Mapping(target = "note", source = "content")
    void updateTripWithNote(NoteCreateDto noteCreateDto, @MappingTarget Trip trip);

    @Mapping(target = "content", source = "note")
    @Mapping(target = "id", source = "id")
    NoteDetailDto toNoteDetailFromTripDto(Trip trip);
}
