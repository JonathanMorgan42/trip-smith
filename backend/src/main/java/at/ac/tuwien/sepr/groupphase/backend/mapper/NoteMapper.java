package at.ac.tuwien.sepr.groupphase.backend.mapper;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.note.NoteLockDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.NoteLock;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface NoteMapper {

    @Mapping(source = "note.id", target = "noteId")
    NoteLockDto mapToLockDto(NoteLock noteLock);
}
