package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.location.LocationCountryDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.note.NoteDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.trip.TripCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.trip.TripDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.trip.TripInviteTokenDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.trip.TripUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.user.UserInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Note;
import at.ac.tuwien.sepr.groupphase.backend.entity.NoteLock;
import at.ac.tuwien.sepr.groupphase.backend.entity.Trip;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.exception.ConflictException;
import at.ac.tuwien.sepr.groupphase.backend.exception.InvalidInviteTokenException;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.OwnerCannotLeaveException;
import at.ac.tuwien.sepr.groupphase.backend.mapper.TripMapper;
import at.ac.tuwien.sepr.groupphase.backend.mapper.UserMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.TripRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.LocationService;
import at.ac.tuwien.sepr.groupphase.backend.service.TripNotificationsService;
import at.ac.tuwien.sepr.groupphase.backend.service.TripService;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.lang.invoke.MethodHandles;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Validated
public class TripServiceImpl implements TripService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private static final long INVITE_TOKEN_EXPIRATION_MINUTES = 24 * 60;
    private final TripRepository tripRepository;
    private final UserService userService;
    private final TripMapper tripMapper;
    private final LocationService locationService;
    private final UserMapper userMapper;
    private final TripNotificationsService notificationsService;

    public TripServiceImpl(TripRepository tripRepository, UserService userService, TripMapper tripMapper, @Lazy LocationService locationService,
                           UserMapper userMapper, TripNotificationsService notificationsService) {
        this.tripRepository = tripRepository;
        this.userService = userService;
        this.tripMapper = tripMapper;
        this.locationService = locationService;
        this.userMapper = userMapper;
        this.notificationsService = notificationsService;
    }

    @Override
    public TripDetailDto createTrip(@Valid TripCreateDto createDto) {
        LOGGER.trace("Creating trip {}", createDto);
        User currentUser = userService.getCurrentUser();
        Trip tripToCreate = tripMapper.tripCreateDtoToEntity(createDto);
        tripToCreate.setOwner(currentUser);
        tripToCreate.setNote(new Note());

        return tripMapper.entityToTripDetailDto(tripRepository.save(tripToCreate), isOwner(tripToCreate));
    }

    @Override
    public TripDetailDto getTripById(@NotNull Long id) throws NotFoundException, AccessDeniedException {
        LOGGER.trace("Getting trip with id {}", id);
        Trip trip = getTripEntityById(id);
        return tripMapper.entityToTripDetailDto(trip, isOwner(trip));
    }


    @Override
    public Trip getTripEntityById(@NotNull Long id) throws NotFoundException, AccessDeniedException {
        Trip t = tripRepository.findById(id).orElseThrow(() -> new NotFoundException("Could not find trip with id " + id));
        checkGeneralAccess(t);
        return t;
    }

    @Override
    public TripDetailDto updateTrip(@Valid TripUpdateDto updateDto) throws AccessDeniedException, NotFoundException {
        LOGGER.trace("Updating trip {}", updateDto);
        Trip tripToUpdate = getTripEntityById(updateDto.id());
        checkPrivilegedAccess(tripToUpdate);
        Trip newTrip = tripMapper.tripUpdateDtoToTrip(updateDto, tripToUpdate);
        checkUpdateDateConflicts(newTrip);
        Trip result = tripRepository.save(newTrip);
        notificationsService.sendNotification(result.getId(), new TripNotification(TripNotificationType.UPDATE, TripNotificationTarget.TRIP));
        return tripMapper.entityToTripDetailDto(result, isOwner(result));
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
            .map(trip -> tripMapper.entityToTripDetailDto(trip, isOwner(trip)))
            .collect(Collectors.toList());
    }

    @Override
    public void deleteTrip(Long id) throws NotFoundException, AccessDeniedException {
        LOGGER.trace("Delete trip with id {}", id);
        this.checkPrivilegedAccess(getTripEntityById(id));
        tripRepository.deleteById(id);
        notificationsService.sendNotification(id, new TripNotification(TripNotificationType.DELETE, TripNotificationTarget.TRIP));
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
        NoteLock lock = trip.getNote().getNoteLock();
        if (lock != null && !lock.getLockedBy().getId().equals(userService.getCurrentUser().getId()) && lock.getExpiresAt().isAfter(LocalDateTime.now())) {
            throw new AccessDeniedException("Note is currently being edited by other User");
        }
        trip.getNote().setContent(setNoteDto.content());
        NoteDto noteDto = tripMapper.toNoteDtoFromTrip(tripRepository.save(trip));
        notificationsService.sendNotification(id, new TripNotification(TripNotificationType.UPDATE, TripNotificationTarget.NOTE));
        return noteDto;
    }

    @Override
    public void checkGeneralAccess(Long tripId) throws NotFoundException, AccessDeniedException {
        getTripEntityById(tripId);
    }

    private void checkGeneralAccess(Trip trip) throws AccessDeniedException {
        LOGGER.trace("Checking if current user has general access to trip {}", trip.getId());
        Long userId = userService.getCurrentUser().getId();
        if (!isOwner(trip)
            && trip.getParticipants().stream().noneMatch(user -> user.getId().equals(userId))) {
            throw new AccessDeniedException("You do not have permission to access this trip");
        }
    }

    private void checkPrivilegedAccess(Trip trip) throws AccessDeniedException {
        LOGGER.trace("Checking if current user has privileged access to trip {}", trip.getId());
        if (!isOwner(trip)) {
            throw new AccessDeniedException("You do not have permission to access this action for this trip");
        }
    }

    private boolean isOwner(Trip trip) {
        return userService.getCurrentUser().getId().equals(trip.getOwner().getId());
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

    @Override
    public TripInviteTokenDto createInviteToken(@NotNull Long id) throws NotFoundException, AccessDeniedException {
        LOGGER.trace("Creating new valid invite token for trip with id {}", id);
        Trip trip = getTripEntityById(id);
        checkPrivilegedAccess(trip);
        String token = UUID.randomUUID().toString();
        while (tripRepository.existsByToken(token)) {
            token = UUID.randomUUID().toString();
        }
        trip.setToken(token);
        trip.setTokenExpiration(LocalDateTime.now().plusMinutes(INVITE_TOKEN_EXPIRATION_MINUTES));
        TripInviteTokenDto result = tripMapper.toInviteTokenDtoFromTrip(tripRepository.save(trip));
        notificationsService.sendNotification(id, new TripNotification(TripNotificationType.UPDATE, TripNotificationTarget.USERS));
        return result;
    }

    @Override
    public TripInviteTokenDto getInviteToken(Long id) throws NotFoundException, AccessDeniedException {
        LOGGER.trace("Retrieve currently valid invite token for trip with id {}", id);
        Trip trip = getTripEntityById(id);
        checkGeneralAccess(trip);
        TripInviteTokenDto tokenDto = tripMapper.toInviteTokenDtoFromTrip(trip);
        if (tokenDto.token() == null || tokenDto.validUntil().isBefore(LocalDateTime.now())) {
            throw new NotFoundException("Could not find valid invite token for this trip");
        }
        return tokenDto;
    }

    @Transactional
    @Override
    public Long processInviteToken(String inviteToken) throws InvalidInviteTokenException {
        LOGGER.trace("Processing invite token for trips");
        Optional<Trip> trip = tripRepository.findByToken(inviteToken);
        if (trip.isEmpty() || trip.get().getTokenExpiration().isBefore(LocalDateTime.now())) {
            throw new InvalidInviteTokenException("There is no trip (currently) associated with this token");
        }
        Trip resultingTrip = trip.get();
        User currentUser = userService.getCurrentUser();
        if (!resultingTrip.getOwner().getId().equals(currentUser.getId())) {
            Set<User> participants = resultingTrip.getParticipants();
            if (participants.stream().map(User::getId).noneMatch(id -> id.equals(currentUser.getId()))) {
                participants.add(currentUser);
                resultingTrip = tripRepository.save(resultingTrip);
                notificationsService.sendNotification(resultingTrip.getId(), new TripNotification(TripNotificationType.UPDATE, TripNotificationTarget.USERS));
                currentUser.getParticipatedTrips().add(resultingTrip);
            }
        }

        return resultingTrip.getId();
    }

    @Override
    public List<UserInfoDto> getTripParticipants(@NotNull Long id) throws NotFoundException, AccessDeniedException {
        LOGGER.trace("Return participants of trip {}", id);
        Trip trip = getTripEntityById(id);
        return trip.getParticipants().stream().map(userMapper::entityToUserInfoDto).toList();
    }

    @Override
    public void deleteTripParticipant(Long tripId, Long userId) throws NotFoundException, AccessDeniedException {
        LOGGER.trace("Removing user with id {} as participant from trip with id {}", userId, tripId);
        Trip trip = getTripEntityById(tripId);
        checkPrivilegedAccess(trip);
        removeParticipantFromTrip(trip, userId);
    }

    @Override
    public void leaveTripAsParticipant(Long id) throws NotFoundException, OwnerCannotLeaveException {
        LOGGER.trace("Removing current user as participant from trip with id {}", id);
        try {
            Trip trip = getTripEntityById(id);
            if (isOwner(trip)) {
                throw new OwnerCannotLeaveException();
            }
            User currentUser = userService.getCurrentUser();
            removeParticipantFromTrip(trip, currentUser.getId());
        } catch (AccessDeniedException e) {
            LOGGER.info("User did not have access to the trip, therefore user was already not participant.");
        }
    }

    private void removeParticipantFromTrip(Trip trip, Long userId) {
        Set<User> updatedParticipants = trip.getParticipants().stream()
            .filter(participant -> !participant.getId().equals(userId))
            .collect(Collectors.toSet());
        trip.setParticipants(updatedParticipants);
        tripRepository.save(trip);
        notificationsService.sendNotification(trip.getId(), new TripNotification(TripNotificationType.DELETE, TripNotificationTarget.USERS));
    }
}