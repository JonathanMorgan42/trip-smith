package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NoteDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TripCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TripDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TripUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Trip;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.mapper.TripMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.TripRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.TripService;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.ValidationException;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.lang.invoke.MethodHandles;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Validated
@RequiredArgsConstructor
public class TripServiceImpl implements TripService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final TripRepository tripRepository;
    private final UserService userService;
    private final TripMapper tripMapper;

    @Override
    public TripDetailDto createTrip(@Valid TripCreateDto createDto) {
        LOGGER.trace("Creating trip {}", createDto);
        User currentUser = userService.getCurrentUser();
        Trip tripToCreate = tripMapper.tripCreateDtoToEntity(createDto);
        tripToCreate.setOwner(currentUser);

        return tripMapper.entityToTripDetailDto(tripRepository.save(tripToCreate));
    }

    @Override
    public TripDetailDto getTripById(@NotNull Long id) throws NotFoundException {
        LOGGER.trace("Getting trip with id {}", id);

        if (id == null) {
            throw new IllegalArgumentException("Id must not be null");
        }

        return tripMapper.entityToTripDetailDto(tripRepository.findById(id).orElseThrow(() -> new NotFoundException("Could not find trip with id " + id)));
    }


    @Override
    public Trip getTripEntityById(Long id) throws NotFoundException {
        return tripRepository.findById(id).orElseThrow(() -> new NotFoundException("Could not find trip with id " + id));
    }

    @Override
    public TripDetailDto updateTrip(@Valid TripUpdateDto updateDto) throws AccessDeniedException, NotFoundException {
        LOGGER.trace("Updating trip {}", updateDto);
        Trip tripToUpdate = getTripEntityById(updateDto.id());
        if (!tripToUpdate.getOwner().getId().equals(userService.getCurrentUser().getId())) {
            throw new AccessDeniedException("You do not have permission to update this trip");
        }

        Trip newTrip = tripMapper.tripUpdateDtoToTrip(updateDto);
        newTrip.setOwner(tripToUpdate.getOwner());
        newTrip.setNote(tripToUpdate.getNote());
        return tripMapper.entityToTripDetailDto(tripRepository.save(newTrip));
    }

    @Override
    public List<TripDetailDto> getTripsForUser() {
        LOGGER.trace("Getting trips for user {}", userService.getCurrentUser().getId());
        List<Trip> trips = tripRepository.findByOwner(userService.getCurrentUser());
        return trips.stream()
            .map(tripMapper::entityToTripDetailDto)
            .collect(Collectors.toList());
    }

    @Override
    public void deleteTrip(Long id) throws NotFoundException, AccessDeniedException { // TODO: return value?
        LOGGER.trace("Delete trip with id {}", id);
        tripRepository.deleteById(id);
    }

    @Override
    public NoteDto getNoteOfTrip(@NotNull Long id) throws NotFoundException, AccessDeniedException {
        Trip trip = getTripEntityById(id);
        if (!hasGeneralAccess(trip)) {
            throw new AccessDeniedException("You do not have permission to access this trip");
        }
        return tripMapper.toNoteDtoFromTrip(trip);
    }

    @Override
    public NoteDto setNoteForTrip(@NotNull Long id, @Valid NoteDto setNoteDto) throws AccessDeniedException, NotFoundException {
        LOGGER.trace("Setting note for trip with id {}", id);
        Trip trip = getTripEntityById(id);
        if (!hasGeneralAccess(trip)) {
            throw new AccessDeniedException("You do not have permission to insert a note into this trip");
        }
        tripMapper.updateTripWithNote(setNoteDto, trip);
        return tripMapper.toNoteDtoFromTrip(tripRepository.save(trip));
    }

    @Override
    public boolean hasGeneralAccess(Trip trip) {
        LOGGER.trace("Checking if current user has general access to trip {}", trip.getId());
        // This will be extended when participants are introduced
        return userService.getCurrentUser().getId().equals(trip.getOwner().getId());
    }

    @Override
    public boolean hasPrivilegedAccess(Trip trip) {
        LOGGER.trace("Checking if current user has privileged access to trip {}", trip.getId());
        return userService.getCurrentUser().getId().equals(trip.getOwner().getId());
    }
}