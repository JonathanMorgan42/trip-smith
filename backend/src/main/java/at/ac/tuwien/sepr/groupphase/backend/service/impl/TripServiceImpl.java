package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.note.NoteDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.trip.TripCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.trip.TripDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.trip.TripInviteTokenDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.trip.TripUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Trip;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.mapper.TripMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.TripRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.TripService;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.lang.invoke.MethodHandles;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Validated
@RequiredArgsConstructor
public class TripServiceImpl implements TripService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private static final long INVITE_TOKEN_EXPIRATION_MINUTES = 24 * 60;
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

    @Transactional
    @Override
    public List<TripDetailDto> getTripsForUser() {
        LOGGER.trace("Getting trips for user {}", userService.getCurrentUser().getId());
        User currentUser = userService.getCurrentUser();
        List<Trip> trips = new ArrayList<>();
        trips.addAll(tripRepository.findByOwner(currentUser));
        trips.addAll(currentUser.getParticipatedTrips());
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

        checkGeneralAccess(trip);

        return tripMapper.toNoteDtoFromTrip(trip);
    }

    @Override
    public NoteDto setNoteForTrip(@NotNull Long id, @Valid NoteDto setNoteDto) throws AccessDeniedException, NotFoundException {
        LOGGER.trace("Setting note for trip with id {}", id);
        Trip trip = getTripEntityById(id);

        checkGeneralAccess(trip);

        tripMapper.updateTripWithNote(setNoteDto, trip);
        return tripMapper.toNoteDtoFromTrip(tripRepository.save(trip));
    }

    @Override
    public void checkGeneralAccess(Trip trip) throws AccessDeniedException {
        LOGGER.trace("Checking if current user has general access to trip {}", trip.getId());
        Long userId = userService.getCurrentUser().getId();
        if (!userId.equals(trip.getOwner().getId())
            && trip.getParticipants().stream().noneMatch(user -> user.getId().equals(userId))) {
            throw new AccessDeniedException("You do not have permission to access this trip");
        }
    }

    @Override
    public void checkPrivilegedAccess(Trip trip) throws AccessDeniedException {
        LOGGER.trace("Checking if current user has privileged access to trip {}", trip.getId());
        if (!userService.getCurrentUser().getId().equals(trip.getOwner().getId())) {
            throw new AccessDeniedException("You do not have permission to access this trip");
        }
    }

    @Override
    public TripInviteTokenDto createInviteToken(@NotNull Long id) throws NotFoundException, AccessDeniedException {
        Trip trip = getTripEntityById(id);
        checkPrivilegedAccess(trip);
        String token = UUID.randomUUID().toString();
        while (tripRepository.existsByToken(token)) {
            token = UUID.randomUUID().toString();
        }
        trip.setToken(token);
        trip.setTokenExpiration(LocalDateTime.now().plusMinutes(INVITE_TOKEN_EXPIRATION_MINUTES));
        return tripMapper.toInviteTokenDtoFromTrip(tripRepository.save(trip));
    }

    @Override
    public TripInviteTokenDto getInviteToken(Long id) throws NotFoundException, AccessDeniedException {
        Trip trip = getTripEntityById(id);
        checkPrivilegedAccess(trip);
        TripInviteTokenDto tokenDto = tripMapper.toInviteTokenDtoFromTrip(trip);
        if (tokenDto.token() == null || tokenDto.validUntil().isBefore(LocalDateTime.now())) {
            throw new NotFoundException("Could not find valid invite token for this trip");
        }
        return tokenDto;
    }

    @Transactional
    @Override
    public Long processInviteToken(String inviteToken) throws NotFoundException {
        Optional<Trip> trip = tripRepository.findByToken(inviteToken);
        if (trip.isEmpty() || trip.get().getTokenExpiration().isBefore(LocalDateTime.now())) {
            throw new NotFoundException("Could not find trip with this invite token");
        }
        Trip resultingTrip = trip.get();
        User currentUser = userService.getCurrentUser();
        if (!resultingTrip.getOwner().getId().equals(currentUser.getId())) {
            Set<User> participants = resultingTrip.getParticipants();
            if (participants.stream().map(User::getId).noneMatch(id -> id.equals(currentUser.getId()))) {
                participants.add(currentUser);
                resultingTrip = tripRepository.save(resultingTrip);
                currentUser.getParticipatedTrips().add(resultingTrip);
            }
        }

        return resultingTrip.getId();
    }
}