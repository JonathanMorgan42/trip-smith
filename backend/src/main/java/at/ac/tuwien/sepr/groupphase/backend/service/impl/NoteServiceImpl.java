package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.note.NoteLockDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Note;
import at.ac.tuwien.sepr.groupphase.backend.entity.NoteLock;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.exception.LockAcquireException;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.mapper.NoteMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.NoteLockRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.NoteRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.NoteService;
import at.ac.tuwien.sepr.groupphase.backend.service.TripNotificationsService;
import at.ac.tuwien.sepr.groupphase.backend.service.TripService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@RequiredArgsConstructor
@Service
public class NoteServiceImpl implements NoteService {
    private final NoteRepository noteRepository;
    private final NoteLockRepository noteLockRepository;
    private final NoteMapper noteMapper;
    private final TripNotificationsService tripNotificationsService;
    private final TripService tripService;

    @Override
    public boolean isLockedForUser(long noteId, User user) {
        checkAccessRights(noteId);
        if (!noteRepository.existsById(noteId)) {
            throw new NotFoundException("Note does not exist");
        }
        return noteLockRepository.existsByNoteIdAndLockedByNotAndExpiresAtAfter(noteId, user, LocalDateTime.now());
    }

    @Transactional
    @Override
    public void lock(long noteId, User user) throws LockAcquireException {
        checkAccessRights(noteId);
        Optional<Note> toLock = noteRepository.findById(noteId);
        if (toLock.isEmpty()) {
            throw new NotFoundException("Note does not exist");
        }
        if (noteLockRepository.existsByNoteIdAndExpiresAtAfter(noteId, LocalDateTime.now())) {
            throw new LockAcquireException("Note is already locked");
        }
        // delete lock with noteId as there might still be an expired lock present and a note can only have one lock
        if (toLock.get().getNoteLock() != null) {
            toLock.ifPresent(note -> {
                note.setNoteLock(null);
                noteRepository.save(note);
            });
        }

        LocalDateTime createTimestamp = LocalDateTime.now();
        NoteLock toInsert = new NoteLock(toLock.get(), user, createTimestamp, createTimestamp.plusHours(1));

        noteLockRepository.save(toInsert);

        getTripIdOfNote(noteId).ifPresent(tripId ->
            tripNotificationsService.sendNotification(tripId, new TripNotification(TripNotificationType.LOCK, TripNotificationTarget.NOTE))
        );
    }

    @Override
    @Transactional
    public void unlock(long noteId, User user) {
        try {
            checkAccessRights(noteId);
        } catch (NotFoundException ignored) {
            //as it is a delete operation it should still return a no content when the note does not exist and not a 404
            return;
        }
        if (noteLockRepository.existsByNoteIdAndLockedBy(noteId, user)) {
            noteRepository.findById(noteId).ifPresent(note -> {
                note.setNoteLock(null);
                noteRepository.save(note);
            });


            getTripIdOfNote(noteId).ifPresent(tripId ->
                tripNotificationsService.sendNotification(tripId, new TripNotification(TripNotificationType.UNLOCK, TripNotificationTarget.NOTE))
            );
        }
    }

    private Optional<Long> getTripIdOfNote(Long noteId) {
        return noteRepository.findById(noteId).map(note -> {
            if (note.getTrip() != null) {
                return note.getTrip().getId();
            }
            if (note.getLocation() != null && note.getLocation().getTrip() != null) {
                return note.getLocation().getTrip().getId();
            }
            if(note.getTransportation() != null && note.getTransportation().getTrip() != null) {
                return note.getTransportation().getTrip().getId();
            }
            return null;
        });
    }

    @Override
    public NoteLockDto getLock(long noteId) {
        return noteMapper.mapToLockDto(noteRepository.findById(noteId).map(Note::getNoteLock).orElseThrow(() -> new NotFoundException("Lock does not exist")));
    }

    private void checkAccessRights(long noteId) throws NotFoundException, AccessDeniedException {
        this.tripService.checkGeneralAccess(getTripIdOfNote(noteId).orElseThrow(() -> new NotFoundException("Trip of note not found")));
    }
}
