package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NoteCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NoteDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Trip;
import at.ac.tuwien.sepr.groupphase.backend.exception.ConflictException;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.mapper.NoteMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.TripRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.NoteService;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.ValidationException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.lang.invoke.MethodHandles;

@Service
@Validated
@RequiredArgsConstructor
public class NoteServiceImpl implements NoteService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final NoteMapper noteMapper;
    private final TripRepository tripRepository;
    private final UserService userService;

    @Override
    public NoteDetailDto createNoteForTrip(Long id, @Valid NoteCreateDto noteCreateDto) throws AccessDeniedException, NotFoundException, ValidationException {
        LOGGER.trace("Creating note for trip with id {}", id);
        if (id == null) {
            throw new IllegalArgumentException("Id must not be null");
        }
        Trip trip = tripRepository.findById(id).orElseThrow(() -> new NotFoundException("Could not find trip with id " + id));
        if (!userService.getCurrentUser().getId().equals(trip.getOwner().getId())) {
            throw new AccessDeniedException("You do not have permission to insert a note into this trip");
        }
        if (trip.getNote() != null) {
            throw new ValidationException("Note already exists");
        }
        noteMapper.updateTripWithNote(noteCreateDto, trip);
        return noteMapper.toNoteDetailFromTripDto(tripRepository.save(trip));
    }
}
