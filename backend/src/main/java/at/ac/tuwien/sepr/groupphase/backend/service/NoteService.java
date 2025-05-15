package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NoteCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NoteDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;

@Validated
public interface NoteService {

    /**
     * Creates a note in the database from a NoteCreateDto.
     *
     * @param id            The id of the trip for which the node should be added
     * @param noteCreateDto The input-data used to create the note
     * @return NoteDetailDto that contains the information about the newly created note
     * @throws NotFoundException if trip with given id is not found
     */
    NoteDetailDto createNoteForTrip(Long id, @Valid NoteCreateDto noteCreateDto) throws NotFoundException;
}
