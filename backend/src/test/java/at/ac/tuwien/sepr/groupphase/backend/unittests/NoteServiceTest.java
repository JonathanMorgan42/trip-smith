package at.ac.tuwien.sepr.groupphase.backend.unittests;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.note.NoteLockDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.user.UserInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Note;
import at.ac.tuwien.sepr.groupphase.backend.entity.NoteLock;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.exception.LockAcquireException;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.mapper.NoteMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.NoteLockRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.NoteRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.TripNotificationsService;
import at.ac.tuwien.sepr.groupphase.backend.service.TripService;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.NoteServiceImpl;
import at.ac.tuwien.sepr.groupphase.backend.utils.LocationBuilders;
import at.ac.tuwien.sepr.groupphase.backend.utils.TransportationBuilders;
import at.ac.tuwien.sepr.groupphase.backend.utils.TripBuilders;
import at.ac.tuwien.sepr.groupphase.backend.utils.UserBuilder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyLong;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NoteServiceTest {

    @Mock
    NoteRepository noteRepository;
    @Mock
    NoteLockRepository noteLockRepository;
    @Mock
    NoteMapper noteMapper;
    @Mock
    TripService tripService;

    @Mock
    TripNotificationsService notificationsService;

    @InjectMocks
    NoteServiceImpl noteService;

    @Test
    void isLockedForUser_returnsTrue_whenNoteExistsAndLocked() {
        User user = UserBuilder.defaultUserWithId();
        when(noteRepository.existsById(1L)).thenReturn(true);
        when(noteLockRepository.existsByNoteIdAndLockedByNotAndExpiresAtAfter(eq(1L), eq(user), any(LocalDateTime.class)))
            .thenReturn(true);
        when(noteRepository.findById(1L)).thenReturn(
            Optional.of(new Note(1L, "test content", TripBuilders.defaultTrip().build(), LocationBuilders.defaultLocation().build(),
                TransportationBuilders.defaultTransportation(), new NoteLock())));

        boolean locked = noteService.isLockedForUser(1L, user);

        assertTrue(locked);
    }

    @Test
    void isLockedForUser_throwsNotFound_whenNoteDoesNotExist() {
        User user = UserBuilder.defaultUserWithId();
        when(noteRepository.existsById(2L)).thenReturn(false);
        when(noteRepository.findById(2L)).thenReturn(
            Optional.of(new Note(1L, "test content", TripBuilders.defaultTrip().build(), LocationBuilders.defaultLocation().build(),
                TransportationBuilders.defaultTransportation(), new NoteLock())));

        assertThrows(NotFoundException.class, () -> noteService.isLockedForUser(2L, user));
    }

    @Test
    void lock_succeeds_whenUnlocked() {
        User user = UserBuilder.defaultUserWithId();
        Note note = new Note(42L, "yay");
        when(noteRepository.findById(1L)).thenReturn(Optional.of(note));
        when(noteLockRepository.existsByNoteIdAndExpiresAtAfter(eq(1L), any(LocalDateTime.class))).thenReturn(false);
        when(noteRepository.findById(1L)).thenReturn(
            Optional.of(new Note(1L, "test content", TripBuilders.defaultTrip().build(), LocationBuilders.defaultLocation().build(),
                TransportationBuilders.defaultTransportation(), new NoteLock())));

        assertDoesNotThrow(() -> noteService.lock(1L, user));
        verify(noteLockRepository).save(any(NoteLock.class));
    }

    @Test
    void lock_throwsNotFound_whenNoteNotFound() {
        User user = UserBuilder.defaultUserWithId();
        when(noteRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> noteService.lock(2L, user));
    }

    @Test
    void lock_throwsLockAcquireException_whenAlreadyLocked() {
        User user = UserBuilder.defaultUserWithId();
        Note note = new Note(42L, "yay");
        when(noteRepository.findById(1L)).thenReturn(Optional.of(note));
        when(noteLockRepository.existsByNoteIdAndExpiresAtAfter(eq(1L), any(LocalDateTime.class))).thenReturn(true);
        when(noteRepository.findById(1L)).thenReturn(
            Optional.of(new Note(1L, "test content", TripBuilders.defaultTrip().build(), LocationBuilders.defaultLocation().build(),
                TransportationBuilders.defaultTransportation(), new NoteLock())));

        assertThrows(LockAcquireException.class, () -> noteService.lock(1L, user));
    }

    @Test
    void unlock_deletes_whenLockedByUser() {
        User user = UserBuilder.defaultUserWithId();
        Note note = new Note(1L, "test content", TripBuilders.defaultTrip().build(), LocationBuilders.defaultLocation().build(),
            TransportationBuilders.defaultTransportation(), new NoteLock());
        when(noteLockRepository.existsByNoteIdAndLockedBy(1L, user)).thenReturn(true);
        when(noteRepository.findById(1L)).thenReturn(
            Optional.of(note));
        noteService.unlock(1L, user);

        verify(noteRepository).save(note);
    }

    @Test
    void unlock_doesNothing_whenNotLockedByUser() {
        User user = UserBuilder.defaultUserWithId();
        when(noteLockRepository.existsByNoteIdAndLockedBy(1L, user)).thenReturn(false);
        when(noteRepository.findById(1L)).thenReturn(
            Optional.of(new Note(1L, "test content", TripBuilders.defaultTrip().build(), LocationBuilders.defaultLocation().build(),
                TransportationBuilders.defaultTransportation(), new NoteLock())));
        noteService.unlock(1L, user);

        verify(noteLockRepository, never()).deleteByNote_Id(anyLong());
    }

    @Test
    void getLock_returnsDto_whenLockExists() {
        User user = UserBuilder.defaultUserWithId();
        NoteLock lock =
            new NoteLock(1L, new Note(42L, "yay"), user, LocalDateTime.of(1, 1, 1, 10, 0), LocalDateTime.of(1, 1, 1, 11, 0));
        lock.getNote().setNoteLock(lock);
        NoteLockDto dto = new NoteLockDto(lock.getLockId(), new UserInfoDto(user.getId(), user.getEmail(), user.getName()));
        when(noteRepository.findById(42L)).thenReturn(Optional.ofNullable(lock.getNote()));
        when(noteMapper.mapToLockDto(lock)).thenReturn(dto);

        NoteLockDto result = noteService.getLock(42L);

        assertEquals(dto, result);
    }

    @Test
    void getLock_throwsNotFound_whenNoLock() {
        when(noteRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> noteService.getLock(1L));
    }
}

