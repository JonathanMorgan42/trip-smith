package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NoteCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NoteDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.service.NoteService;
import lombok.RequiredArgsConstructor;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.lang.invoke.MethodHandles;

@RestController
@RequestMapping("/api/v1/notes")
@Secured("ROLE_USER")
@RequiredArgsConstructor
public class NoteEndpoint {
    private static final org.slf4j.Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final NoteService noteService;

    @PostMapping("/trip/{id}")
    @Secured("ROLE_USER")
    @ResponseStatus(HttpStatus.CREATED)
    public NoteDetailDto createNoteForTrip(@PathVariable("id") Long id, @RequestBody NoteCreateDto noteCreateDto) {
        LOGGER.info("POST /api/v1/note/trip/{id} Creating note for trip {} with following content: {}", id, noteCreateDto);

        return noteService.createNoteForTrip(id, noteCreateDto);
    }
}
