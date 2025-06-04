package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.location.LocationCountryDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.location.LocationDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.note.NoteDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.trip.TripCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.trip.TripDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.trip.TripUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Trip;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.exception.ConflictException;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.mapper.TripMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.TripRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.LocationService;
import at.ac.tuwien.sepr.groupphase.backend.service.TripService;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.lang.invoke.MethodHandles;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Validated
public class TripServiceImpl implements TripService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final TripRepository tripRepository;
    private final UserService userService;
    private final TripMapper tripMapper;
    private final LocationService locationService;

    public TripServiceImpl(TripRepository tripRepository, UserService userService, TripMapper tripMapper, @Lazy LocationService locationService) {
        this.tripRepository = tripRepository;
        this.userService = userService;
        this.tripMapper = tripMapper;
        this.locationService = locationService;
    }

    @Override
    public TripDetailDto createTrip(@Valid TripCreateDto createDto) {
        LOGGER.trace("Creating trip {}", createDto);
        User currentUser = userService.getCurrentUser();
        Trip tripToCreate = tripMapper.tripCreateDtoToEntity(createDto);
        tripToCreate.setOwner(currentUser);

        return tripMapper.entityToTripDetailDto(tripRepository.save(tripToCreate));
    }

    @Override
    public TripDetailDto getTripById(@NotNull Long id) throws NotFoundException, AccessDeniedException {
        LOGGER.trace("Getting trip with id {}", id);
        return tripMapper.entityToTripDetailDto(getTripEntityById(id));
    }


    @Override
    public Trip getTripEntityById(@NotNull Long id) throws NotFoundException {
        Trip t = tripRepository.findById(id).orElseThrow(() -> new NotFoundException("Could not find trip with id " + id));
        checkGeneralAccess(t);
        return t;
    }

    @Override
    public TripDetailDto updateTrip(@Valid TripUpdateDto updateDto) throws AccessDeniedException, NotFoundException {
        LOGGER.trace("Updating trip {}", updateDto);
        Trip tripToUpdate = getTripEntityById(updateDto.id());
        checkPrivilegedAccess(tripToUpdate);
        Trip newTrip = tripMapper.tripUpdateDtoToTrip(updateDto);
        checkUpdateDateConflicts(newTrip);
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
    public void deleteTrip(Long id) throws NotFoundException, AccessDeniedException {
        LOGGER.trace("Delete trip with id {}", id);
        this.checkPrivilegedAccess(getTripEntityById(id));
        tripRepository.deleteById(id);
    }

    @Override
    public NoteDto getNoteOfTrip(@NotNull Long id) throws NotFoundException, AccessDeniedException {
        LOGGER.trace("Getting note for trip with id {}", id);
        Trip trip = getTripEntityById(id);
        return tripMapper.toNoteDtoFromTrip(trip);
    }

    @Override
    public NoteDto setNoteForTrip(@NotNull Long id, @Valid NoteDto setNoteDto) throws AccessDeniedException, NotFoundException {
        LOGGER.trace("Setting note for trip with id {}", id);
        Trip trip = getTripEntityById(id);
        tripMapper.updateTripWithNote(setNoteDto, trip);
        return tripMapper.toNoteDtoFromTrip(tripRepository.save(trip));
    }

    @Override
    public void checkGeneralAccess(Long tripId) throws NotFoundException, AccessDeniedException {
        getTripEntityById(tripId);
    }

    private void checkGeneralAccess(Trip trip) throws AccessDeniedException {
        LOGGER.trace("Checking if current user has general access to trip {}", trip.getId());
        if (!userService.getCurrentUser().getId().equals(trip.getOwner().getId())) {
            throw new AccessDeniedException("You do not have permission to access this action for this trip");
        }
    }

    private void checkPrivilegedAccess(Trip trip) throws AccessDeniedException {
        LOGGER.trace("Checking if current user has privileged access to trip {}", trip.getId());
        if (!userService.getCurrentUser().getId().equals(trip.getOwner().getId())) {
            throw new AccessDeniedException("You do not have permission to access this action for this trip");
        }
    }

    private void checkUpdateDateConflicts(Trip trip) {
        List<LocationCountryDto> locations = locationService.getLocationsByTripId(trip.getId());
        Map<String, String> dateConflict = new HashMap<>();
        locations.stream().filter(location -> location.endDate().isAfter(trip.getEndDate())).findAny().ifPresent(location -> {
            dateConflict.put("endDate", "New end date conflicts with dates of included locations");
        });
        locations.stream().filter(location -> location.startDate().isBefore(trip.getStartDate())).findAny().ifPresent(location -> {
            dateConflict.put("startDate", "New start date conflicts with dates of included locations");
        });
        if (!dateConflict.isEmpty()) {
            throw new ConflictException("Update of trip failed due to conflicts", dateConflict);
        }
    }
}