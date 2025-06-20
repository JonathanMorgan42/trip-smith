package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.note.NoteLockDto;
import at.ac.tuwien.sepr.groupphase.backend.service.NoteService;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/v1/notes")
@RequiredArgsConstructor
public class NoteEndpoint {
    private final NoteService noteService;
    private final UserService userService;

    @GetMapping("/{noteId}/isLocked")
    @Secured("ROLE_USER")
    public ResponseEntity<Boolean> isLockedForUser(@PathVariable("noteId") Long noteId) {
        return ResponseEntity.ok(noteService.isLockedForUser(noteId, userService.getCurrentUser()));
    }

    @GetMapping("/{noteId}/lock")
    @Secured("ROLE_USER")
    public ResponseEntity<NoteLockDto> getLock(@PathVariable("noteId") Long noteId) {
        return ResponseEntity.ok(noteService.getLock(noteId));
    }

    @PostMapping("/{noteId}/lock")
    @Secured("ROLE_USER")
    public ResponseEntity<Void> lockNote(@PathVariable("noteId") Long noteId) {
        noteService.lock(noteId, userService.getCurrentUser());

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/{noteId}/lock")
    @Secured("ROLE_USER")
    public ResponseEntity<Void> unlockNote(@PathVariable("noteId") Long noteId) {
        noteService.unlock(noteId, userService.getCurrentUser());

        return ResponseEntity.noContent().build();
    }
}
