package at.ac.tuwien.sepr.groupphase.backend.unittests;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.location.LocationDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.location.LocationUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.trip.TripCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.trip.TripDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.trip.TripUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.user.UserInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Location;
import at.ac.tuwien.sepr.groupphase.backend.entity.Trip;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.mapper.TripMapper;
import at.ac.tuwien.sepr.groupphase.backend.mapper.UserMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.TripRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.LocationService;
import at.ac.tuwien.sepr.groupphase.backend.service.TripNotificationsService;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.TripNotification;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.TripNotificationTarget;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.TripNotificationType;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.TripServiceImpl;
import at.ac.tuwien.sepr.groupphase.backend.utils.LocationBuilders;
import at.ac.tuwien.sepr.groupphase.backend.utils.TripBuilders;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static at.ac.tuwien.sepr.groupphase.backend.utils.UserBuilder.defaultUserInfoDtoBuilder;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class TripServiceTest {

    private final UserMapper userMapper = Mappers.getMapper(UserMapper.class);
    @Mock
    private TripRepository tripRepository;
    @Mock
    private UserService userService;
    @Mock
    private Authentication authentication;
    @Mock
    private TripNotificationsService notificationsService;
    @InjectMocks
    private TripServiceImpl tripService;
    @Mock
    private TripMapper tripMapper;
    @Mock
    private LocationService locationService;

    private static Trip setupTripWithUsersForParticipantTests() {
        Trip trip = new Trip("test", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 8));
        User user = new User("test", "test", "test");
        User user1 = new User("user1", "user1@test.at", "test");
        User user2 = new User("user2", "user2@test.at", "test");
        User user3 = new User("user3", "user3@test.at", "test");
        Set<User> participants = Set.of(user1, user2, user3);
        user.setId(1L);
        user1.setId(2L);
        user2.setId(3L);
        user3.setId(4L);
        trip.setOwner(user);
        trip.setParticipants(participants);
        trip.setId(1L);
        return trip;
    }

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        tripService = new TripServiceImpl(tripRepository, userService, tripMapper, locationService, userMapper, notificationsService);
    }

    @Test
    public void createTrip_success() {

        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(5);
        TripCreateDto tripCreateDto = new TripCreateDto("Test Trip", startDate, endDate);

        Trip savedTrip = new Trip();
        savedTrip.setId(1L);
        savedTrip.setName("Test Trip");
        savedTrip.setStartDate(startDate);
        savedTrip.setEndDate(endDate);
        User user = new User("test", "test@test.test", "pw");
        user.setId(1L);
        savedTrip.setOwner(user);

        SecurityContextHolder.getContext().setAuthentication(authentication);

        Mockito.when(tripRepository.save(any(Trip.class))).thenReturn(savedTrip);
        Mockito.when(userService.getCurrentUser()).thenReturn(user);

        Mockito.when(tripMapper.tripCreateDtoToEntity(tripCreateDto)).thenReturn(savedTrip);

        TripDetailDto tripDetailDto = new TripDetailDto(1L, "Test Trip", startDate, endDate, defaultUserInfoDtoBuilder().build(), true);
        Mockito.when(tripMapper.entityToTripDetailDto(savedTrip, true)).thenReturn(tripDetailDto);

        TripDetailDto result = tripService.createTrip(tripCreateDto);

        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals("Test Trip", result.name());
        assertEquals(startDate, result.startDate());
        assertEquals(endDate, result.endDate());
    }

    @Test
    public void createTrip_nullTrip_throwsException() {
        SecurityContextHolder.getContext().setAuthentication(authentication);
        assertThrows(NullPointerException.class, () -> tripService.createTrip(null));
    }

    @Test
    public void createTrip_invalidDates_throwsException() {
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.minusDays(1);
        TripCreateDto tripCreateDto = new TripCreateDto("Test Trip", startDate, endDate);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        assertThrows(NullPointerException.class, () -> tripService.createTrip(tripCreateDto));
    }

    @Test
    public void getTripById_success() {
        Long tripId = 1L;
        Trip trip = new Trip();
        trip.setId(tripId);
        trip.setName("Test Trip");
        trip.setStartDate(LocalDate.now());
        trip.setEndDate(LocalDate.now().plusDays(5));
        User user = new User("test", "test@test.test", "pw");
        user.setId(1L);
        trip.setOwner(user);

        TripDetailDto tripDetailDto =
            new TripDetailDto(tripId, trip.getName(), trip.getStartDate(), trip.getEndDate(), defaultUserInfoDtoBuilder().build(), true);

        SecurityContextHolder.getContext().setAuthentication(authentication);

        Mockito.when(tripRepository.findById(tripId)).thenReturn(Optional.of(trip));
        Mockito.when(tripMapper.entityToTripDetailDto(trip, true)).thenReturn(tripDetailDto);
        Mockito.when(userService.getCurrentUser()).thenReturn(user);


        TripDetailDto result = tripService.getTripById(tripId);

        assertNotNull(result);
        assertEquals(tripId, result.id());
        assertEquals("Test Trip", result.name());
    }

    @Test
    public void getTripById_nullId_throwsException() throws Exception {
        Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
        Assertions.assertFalse(validator.forExecutables()
            .validateParameters(tripService,
                TripServiceImpl.class.getMethod("getTripById", Long.class), new Object[] {null})
            .isEmpty());
    }

    @Test
    public void createTrip_emptyName_throwsException() {
        TripCreateDto tripCreateDto = new TripCreateDto("", LocalDate.now(), LocalDate.now().plusDays(5));

        SecurityContextHolder.getContext().setAuthentication(authentication);

        assertThrows(NullPointerException.class, () -> tripService.createTrip(tripCreateDto));
    }

    @Test
    public void updateTrip_success() {
        Long id = 1L;
        Trip trip = new Trip("test", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 8));
        User user = new User("test", "test", "test");
        user.setId(id);
        LocalDate expectedStartDate = LocalDate.of(2027, 2, 8);
        LocalDate expectedEndDate = LocalDate.of(2027, 4, 1);
        TripUpdateDto updateDto = new TripUpdateDto(id, "newTest", expectedStartDate, expectedEndDate);
        Trip expectedTrip = new Trip("newTest", expectedStartDate, expectedEndDate);
        trip.setId(id);
        trip.setOwner(user);
        expectedTrip.setId(id);
        expectedTrip.setOwner(user);
        TripDetailDto expectedDetailDto = new TripDetailDto(1L, "newTest", expectedStartDate, expectedEndDate, defaultUserInfoDtoBuilder().build(), true);

        SecurityContextHolder.getContext().setAuthentication(authentication);

        Mockito.when(tripRepository.findById(id)).thenReturn(Optional.of(trip));
        Mockito.when(userService.getCurrentUser()).thenReturn(user);
        Mockito.when(tripRepository.save(argThat(saveTrip -> Objects.equals(saveTrip.getId(), id)))).thenReturn(expectedTrip);
        Mockito.when(tripMapper.entityToTripDetailDto(expectedTrip, true)).thenReturn(expectedDetailDto);
        Mockito.when(tripMapper.tripUpdateDtoToTrip(updateDto, trip)).thenReturn(expectedTrip);
        TripDetailDto result = tripService.updateTrip(updateDto);

        assertEquals(id, result.id());
        assertEquals("newTest", result.name());
        assertEquals(expectedStartDate, result.startDate());
        assertEquals(expectedEndDate, result.endDate());
        assertEquals(user.getName(), result.owner().name());
    }

    @Test
    public void updateTrip_userIsNotOwner() {
        Long id = 1L;
        Trip trip = new Trip("test", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 8));
        User user = new User("test", "test", "test");
        user.setId(id);
        User notFound = new User("notFound", "notFound", "notFound");
        notFound.setId(0L);
        TripUpdateDto updateDto = new TripUpdateDto(id, "newTest", LocalDate.of(2027, 2, 8), LocalDate.of(2027, 4, 1));
        trip.setId(id);
        trip.setOwner(user);

        SecurityContextHolder.getContext().setAuthentication(authentication);

        Mockito.when(tripRepository.findById(id)).thenReturn(Optional.of(trip));
        Mockito.when(userService.getCurrentUser()).thenReturn(notFound);

        assertThrows(AccessDeniedException.class, () -> tripService.updateTrip(updateDto));
    }

    @Test
    public void updateTrip_validationFails() {
        Long id = 1L;
        Trip trip = new Trip("test", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 8));
        User user = new User("test", "test", "test");
        TripUpdateDto updateDto = new TripUpdateDto(id, "", LocalDate.of(2012, 2, 8), LocalDate.of(2011, 4, 1));
        trip.setId(id);
        trip.setOwner(user);

        SecurityContextHolder.getContext().setAuthentication(authentication);

        assertThrows(NotFoundException.class, () -> tripService.updateTrip(updateDto));
    }

    @Test
    public void getTripsForUser_success() {
        User user = new User("test", "test", "test");
        user.setId(1L);
        LocalDate startDate = LocalDate.of(2222, 1, 1);
        LocalDate endDate = LocalDate.of(2222, 1, 8);
        Trip trip1 = new Trip("1", startDate, endDate);
        trip1.setId(1L);
        trip1.setOwner(user);
        Trip trip2 = new Trip("2", startDate, endDate);
        trip2.setId(2L);
        trip2.setOwner(user);
        List<Trip> savedTrips = List.of(trip1, trip2);
        UserInfoDto userInfoDto = defaultUserInfoDtoBuilder().name(user.getName()).build();
        TripDetailDto expected1 = new TripDetailDto(1L, "1", startDate, endDate, userInfoDto, true);
        TripDetailDto expected2 = new TripDetailDto(2L, "2", startDate, endDate, userInfoDto, true);
        List<TripDetailDto> expectedTrips = List.of(expected1, expected2);

        SecurityContextHolder.getContext().setAuthentication(authentication);

        Mockito.when(userService.getCurrentUser()).thenReturn(user);
        Mockito.when(tripRepository.findByOwner(user)).thenReturn(savedTrips);
        Mockito.when(tripMapper.entityToTripDetailDto(trip1, true)).thenReturn(expected1);
        Mockito.when(tripMapper.entityToTripDetailDto(trip2, true)).thenReturn(expected2);

        List<TripDetailDto> result = tripService.getTripsForUser();

        assertNotNull(result);
        assertEquals(expectedTrips.size(), result.size());
        for (int i = 0; i < expectedTrips.size(); i++) {
            assertEquals(expectedTrips.get(i), result.get(i));
        }
    }

    @Test
    public void deleteTrip_success() {
        Long id = 1L;
        Trip trip = new Trip("test", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 8));
        User user = new User("test", "test", "test");
        user.setId(1L);
        trip.setOwner(user);

        SecurityContextHolder.getContext().setAuthentication(authentication);
        Mockito.when(userService.getCurrentUser()).thenReturn(user);
        Mockito.when(tripRepository.findById(id)).thenReturn(Optional.of(trip));

        assertDoesNotThrow(() -> tripService.deleteTrip(id));
    }

    @Test
    public void getParticipantsOfTrip_asOwnerOfTrip_success() {
        Trip trip = setupTripWithUsersForParticipantTests();
        Set<User> participants = trip.getParticipants();

        Mockito.when(userService.getCurrentUser()).thenReturn(trip.getOwner());
        Mockito.when(tripRepository.findById(trip.getId())).thenReturn(Optional.of(trip));
        List<UserInfoDto> result = tripService.getTripParticipants(trip.getId());
        participants.forEach(participant -> assertTrue(result.contains(userMapper.entityToUserInfoDto(participant))));
    }

    @Test
    public void getParticipantsOfTrip_asParticipantOfTrip_success() {
        Trip trip = setupTripWithUsersForParticipantTests();
        Set<User> participants = trip.getParticipants();
        Mockito.when(userService.getCurrentUser()).thenReturn(participants.stream().findFirst().get());
        Mockito.when(tripRepository.findById(trip.getId())).thenReturn(Optional.of(trip));
        List<UserInfoDto> result = tripService.getTripParticipants(trip.getId());
        participants.forEach(participant -> assertTrue(result.contains(userMapper.entityToUserInfoDto(participant))));
    }

    @Test
    public void getParticipantsOfTrip_tripNotFound_throwsNotFoundException() {
        Long id = 1L;
        Mockito.when(tripRepository.findById(id)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> tripService.getTripParticipants(id));
    }

    @Test
    public void getParticipantsOfTrip_userNotInTrip_throwsAccessDeniedException() {
        Trip trip = setupTripWithUsersForParticipantTests();
        User user = new User("user4", "user4@test.at", "test");
        user.setId(5L);

        Mockito.when(userService.getCurrentUser()).thenReturn(user);
        Mockito.when(tripRepository.findById(trip.getId())).thenReturn(Optional.of(trip));
        assertThrows(AccessDeniedException.class, () -> tripService.getTripParticipants(trip.getId()));
    }

    @Test
    void updateTrip_shouldCallSendNotification() {
        Long tripId = 42L;
        User user = new User("test", "test@test.test", "pw");
        user.setId(1L);
        Trip trip = TripBuilders.defaultTrip().build();
        trip.setOwner(user);
        TripDetailDto tripDetailDto = TripBuilders.defaultTripDetailDto().build();
        TripUpdateDto tripUpdateDto = TripBuilders.defaultTripUpdateDto().build();


        Mockito.when(tripRepository.findById(tripId)).thenReturn(Optional.of(trip));
        Mockito.when(userService.getCurrentUser()).thenReturn(user);
        Mockito.when(tripRepository.save(argThat(saveTrip -> Objects.equals(saveTrip.getId(), tripId)))).thenReturn(trip);
        Mockito.when(tripMapper.entityToTripDetailDto(trip, true)).thenReturn(tripDetailDto);
        Mockito.when(tripMapper.tripUpdateDtoToTrip(tripUpdateDto, trip)).thenReturn(trip);
        // Act
        tripService.updateTrip(tripUpdateDto);

        // Assert
        verify(notificationsService, times(1))
            .sendNotification(eq(trip.getId()), any(TripNotification.class));

        ArgumentCaptor<TripNotification> captor = ArgumentCaptor.forClass(TripNotification.class);
        verify(notificationsService).sendNotification(eq(trip.getId()), captor.capture());

        TripNotification notification = captor.getValue();
        assertEquals(TripNotificationType.UPDATE, notification.type());
        assertEquals(TripNotificationTarget.TRIP, notification.target());
    }

    @Test
    void deleteTrip_shouldCallSendNotification() {
        Long tripId = 42L;
        User user = new User("test", "test@test.test", "pw");
        user.setId(1L);
        Trip trip = TripBuilders.defaultTrip().build();
        trip.setOwner(user);


        Mockito.when(tripRepository.findById(tripId)).thenReturn(Optional.of(trip));
        Mockito.when(userService.getCurrentUser()).thenReturn(user);
        // Act
        tripService.deleteTrip(tripId);

        // Assert
        verify(notificationsService, times(1))
            .sendNotification(eq(trip.getId()), any(TripNotification.class));

        ArgumentCaptor<TripNotification> captor = ArgumentCaptor.forClass(TripNotification.class);
        verify(notificationsService).sendNotification(eq(trip.getId()), captor.capture());

        TripNotification notification = captor.getValue();
        assertEquals(TripNotificationType.DELETE, notification.type());
        assertEquals(TripNotificationTarget.TRIP, notification.target());
    }

    @Test
    public void removeParticipantOfTrip_success() {
        Long id = 1L;
        Trip trip = new Trip("test", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 8));
        User user = new User("test", "test", "test");
        User user1 = new User("user1", "user1@test.at", "test");
        trip.setId(id);
        user.setId(1L);
        user1.setId(2L);
        user1.setParticipatedTrips(Set.of(trip));
        trip.setOwner(user);
        trip.setParticipants(Set.of(user1));
        Mockito.when(userService.getCurrentUser()).thenReturn(user);
        Mockito.when(tripRepository.findById(id)).thenReturn(Optional.of(trip));
        assertDoesNotThrow(() -> tripService.deleteTripParticipant(id, user1.getId()));
        assertTrue(trip.getParticipants().isEmpty());
    }

    @Test
    public void leaveTripAsParticipant_success() {
        Long id = 1L;
        Trip trip = new Trip("test", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 8));
        User user = new User("test", "test", "test");
        User user1 = new User("user1", "user1@test.at", "test");
        trip.setId(id);
        user.setId(1L);
        user1.setId(2L);
        user1.setParticipatedTrips(Set.of(trip));
        trip.setOwner(user);
        trip.setParticipants(Set.of(user1));
        Mockito.when(userService.getCurrentUser()).thenReturn(user1);
        Mockito.when(tripRepository.findById(id)).thenReturn(Optional.of(trip));
        assertDoesNotThrow(() -> tripService.leaveTripAsParticipant(id));
        assertTrue(trip.getParticipants().isEmpty());
    }

    @Test
    public void leaveTripAsParticipant_userIsNotParticipant_doesNotChangeEntities() {
        Long id = 1L;
        Trip trip = new Trip("test", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 8));
        User user = new User("test", "test", "test");
        User user1 = new User("user1", "user1@test.at", "test");
        trip.setId(id);
        user.setId(1L);
        user1.setId(2L);
        user1.setParticipatedTrips(Set.of());
        trip.setOwner(user);
        trip.setParticipants(Set.of());
        Mockito.when(userService.getCurrentUser()).thenReturn(user1);
        Mockito.when(tripRepository.findById(id)).thenReturn(Optional.of(trip));
        assertDoesNotThrow(() -> tripService.leaveTripAsParticipant(id));
        assertTrue(trip.getParticipants().isEmpty());
    }

    @Test
    public void removeParticipantOfTrip_tripHasMultipleParticipants_success() {
        Trip trip = setupTripWithUsersForParticipantTests();
        User user1 = trip.getParticipants().stream().findFirst().get();
        Set<User> resultingSet = trip.getParticipants().stream()
            .filter(participant -> !participant.getId().equals(user1.getId())).collect(Collectors.toSet());
        trip.getParticipants().forEach(participant -> participant.setParticipatedTrips(Set.of(trip)));
        Mockito.when(userService.getCurrentUser()).thenReturn(trip.getOwner());
        Mockito.when(tripRepository.findById(trip.getId())).thenReturn(Optional.of(trip));
        assertDoesNotThrow(() -> tripService.deleteTripParticipant(trip.getId(), user1.getId()));
        assertEquals(resultingSet, trip.getParticipants());
        assertFalse(trip.getParticipants().isEmpty());
    }

    @Test
    public void leaveTripAsParticipant_tripHasMultipleParticipants_success() {
        Trip trip = setupTripWithUsersForParticipantTests();
        User user1 = trip.getParticipants().stream().findFirst().get();
        Set<User> resultingSet = trip.getParticipants().stream()
            .filter(participant -> !participant.getId().equals(user1.getId())).collect(Collectors.toSet());
        trip.getParticipants().forEach(participant -> participant.setParticipatedTrips(Set.of(trip)));
        Mockito.when(userService.getCurrentUser()).thenReturn(user1);
        Mockito.when(tripRepository.findById(trip.getId())).thenReturn(Optional.of(trip));
        assertDoesNotThrow(() -> tripService.leaveTripAsParticipant(trip.getId()));
        assertEquals(resultingSet, trip.getParticipants());
        assertFalse(trip.getParticipants().isEmpty());
    }
}