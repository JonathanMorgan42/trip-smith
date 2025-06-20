package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.note.NoteLockDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.exception.LockAcquireException;

public interface NoteService {

    boolean isLockedForUser(long noteId, User user);

    void lock(long noteId, User user) throws LockAcquireException;

    void unlock(long noteId, User user);

    NoteLockDto getLock(long noteId);
}
