package at.ac.tuwien.sepr.groupphase.backend.unittests;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.trip.TripInviteTokenDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Trip;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.exception.InvalidInviteTokenException;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.mapper.TripMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.TripRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.LocationService;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.TripServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
public class TripInviteServiceTest {
    @Mock
    TripRepository tripRepository;
    @Mock
    UserService userService;
    @Mock
    LocationService locationService;

    private final TripMapper tripMapper = Mappers.getMapper(TripMapper.class);

    @InjectMocks
    TripServiceImpl tripService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        tripService = new TripServiceImpl(tripRepository, userService, tripMapper, locationService);
    }

    @Test
    public void createTripInviteToken_success() {
        Long tripId = 1L;
        User user = new User("test", "test@test.test", "pw");
        user.setId(1L);
        Trip trip = new Trip();
        trip.setId(tripId);
        trip.setOwner(user);

        Mockito.when(tripRepository.findById(tripId)).thenReturn(Optional.of(trip));
        Mockito.when(userService.getCurrentUser()).thenReturn(user);
        Mockito.when(tripRepository.save(trip)).thenReturn(trip);

        TripInviteTokenDto result = tripService.createInviteToken(tripId);
        assertNotNull(result);
        assertNotNull(result.token());
        assertNotNull(result.validUntil());
        assertTrue(result.validUntil().isAfter(LocalDateTime.now()));
        assertEquals(result.token(), trip.getToken());
        assertDoesNotThrow(() -> UUID.fromString(result.token()));
    }

    @Test
    public void createTripInviteToken_userIsNotOwner_returnsAccessDenied() {
        Long tripId = 1L;
        User user = new User("test", "test@test.test", "pw");
        user.setId(1L);
        User user2 = new User("test", "test2@test.test", "pw");
        user2.setId(2L);
        Trip trip = new Trip();
        trip.getParticipants().add(user2);
        trip.setId(tripId);
        trip.setOwner(user);

        Mockito.when(tripRepository.findById(tripId)).thenReturn(Optional.of(trip));
        Mockito.when(userService.getCurrentUser()).thenReturn(user2);

        assertThrows(AccessDeniedException.class, () -> tripService.createInviteToken(tripId));
    }

    @Test
    public void createTripInviteToken_tripDoesNotExist_returnsNotFound() {
        Long tripId = 1L;
        Mockito.when(tripRepository.findById(tripId)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> tripService.createInviteToken(tripId));
    }

    @Test
    public void getTripInviteToken_success() {
        Long tripId = 1L;
        User user = new User("test", "test@test.test", "pw");
        user.setId(1L);
        Trip trip = new Trip();
        trip.setId(tripId);
        trip.setOwner(user);
        trip.setToken(UUID.randomUUID().toString());
        trip.setTokenExpiration(LocalDateTime.now().plusMinutes(60));

        Mockito.when(tripRepository.findById(tripId)).thenReturn(Optional.of(trip));
        Mockito.when(userService.getCurrentUser()).thenReturn(user);

        TripInviteTokenDto result = tripService.getInviteToken(tripId);
        assertNotNull(result);
        assertNotNull(result.token());
        assertNotNull(result.validUntil());
        assertEquals(result.token(), trip.getToken());
        assertDoesNotThrow(() -> UUID.fromString(result.token()));
    }

    @Test
    public void getTripInviteToken_userIsNotOwner_returnsAccessDenied() {
        Long tripId = 1L;
        User user = new User("test", "test@test.test", "pw");
        user.setId(1L);
        User user2 = new User("test", "test2@test.test", "pw");
        user2.setId(2L);
        Trip trip = new Trip();
        trip.getParticipants().add(user2);
        trip.setId(tripId);
        trip.setOwner(user);

        Mockito.when(tripRepository.findById(tripId)).thenReturn(Optional.of(trip));
        Mockito.when(userService.getCurrentUser()).thenReturn(user2);

        assertThrows(AccessDeniedException.class, () -> tripService.getInviteToken(tripId));
    }

    @Test
    public void getTripInviteToken_tripDoesNotExist_returnsNotFound() {
        Long tripId = 1L;
        Mockito.when(tripRepository.findById(tripId)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> tripService.getInviteToken(tripId));
    }

    @Test
    public void getTripInviteToken_tokenIsNull_returnsNotFound() {
        Long tripId = 1L;
        User user = new User("test", "test@test.test", "pw");
        user.setId(1L);
        Trip trip = new Trip();
        trip.setId(tripId);
        trip.setOwner(user);

        Mockito.when(tripRepository.findById(tripId)).thenReturn(Optional.of(trip));
        Mockito.when(userService.getCurrentUser()).thenReturn(user);

        assertThrows(NotFoundException.class, () -> tripService.getInviteToken(tripId));
    }

    @Test
    public void getTripInviteToken_tokenIsExpired_returnsNotFound() {
        Long tripId = 1L;
        User user = new User("test", "test@test.test", "pw");
        user.setId(1L);
        Trip trip = new Trip();
        trip.setId(tripId);
        trip.setOwner(user);
        trip.setToken(UUID.randomUUID().toString());
        trip.setTokenExpiration(LocalDateTime.now().minusMinutes(60));

        Mockito.when(tripRepository.findById(tripId)).thenReturn(Optional.of(trip));
        Mockito.when(userService.getCurrentUser()).thenReturn(user);

        assertThrows(NotFoundException.class, () -> tripService.getInviteToken(tripId));
    }

    @Test
    public void processTripInviteToken_success() {
        String token = UUID.randomUUID().toString();
        Long tripId = 1L;
        User user = new User("test", "test@test.test", "pw");
        User user2 = new User("test", "test2@test.test", "pw");
        user.setId(1L);
        Trip trip = new Trip();
        trip.setId(tripId);
        trip.setOwner(user);
        trip.setToken(token);
        trip.setTokenExpiration(LocalDateTime.now().plusMinutes(60));

        Mockito.when(tripRepository.findByToken(token)).thenReturn(Optional.of(trip));
        Mockito.when(userService.getCurrentUser()).thenReturn(user2);
        Mockito.when(tripRepository.save(trip)).thenReturn(trip);

        Long result = tripService.processInviteToken(token);
        assertNotNull(result);
        assertEquals(tripId, result);
        assertTrue(trip.getParticipants().contains(user2));
    }

    @Test
    public void processTripInviteToken_tripDoesNotExist_returnsNotFound() {
        String token = UUID.randomUUID().toString();

        Mockito.when(tripRepository.findByToken(token)).thenReturn(Optional.empty());

        assertThrows(InvalidInviteTokenException.class, () -> tripService.processInviteToken(token));
    }

    @Test
    public void processTripInviteToken_userIsOwner_doesNotChangeTrip() {
        String token = UUID.randomUUID().toString();
        Long tripId = 1L;
        User user = new User("test", "test@test.test", "pw");
        user.setId(1L);
        Trip trip = new Trip();
        trip.setId(tripId);
        trip.setOwner(user);
        trip.setToken(token);
        trip.setTokenExpiration(LocalDateTime.now().plusMinutes(60));

        Mockito.when(tripRepository.findByToken(token)).thenReturn(Optional.of(trip));
        Mockito.when(userService.getCurrentUser()).thenReturn(user);

        Long result = tripService.processInviteToken(token);
        assertNotNull(result);
        assertEquals(tripId, result);
        assertTrue(trip.getParticipants().isEmpty());
    }

    @Test
    public void processTripInviteToken_alreadyParticipant_doesNotChangeTrip() {
        String token = UUID.randomUUID().toString();
        Long tripId = 1L;
        User user = new User("test", "test@test.test", "pw");
        User user2 = new User("test", "test2@test.test", "pw");
        user.setId(1L);
        user2.setId(2L);
        Trip trip = new Trip();
        trip.setId(tripId);
        trip.setOwner(user);
        trip.setToken(token);
        trip.setTokenExpiration(LocalDateTime.now().plusMinutes(60));
        trip.getParticipants().add(user2);

        Mockito.when(tripRepository.findByToken(token)).thenReturn(Optional.of(trip));
        Mockito.when(userService.getCurrentUser()).thenReturn(user2);

        Long result = tripService.processInviteToken(token);
        assertNotNull(result);
        assertEquals(tripId, result);
        assertEquals(1, trip.getParticipants().size());
    }

    @Test
    public void processTripInviteToken_tokenIsExpired_returnsNotFound() {
        String token = UUID.randomUUID().toString();
        Long tripId = 1L;
        User user = new User("test", "test@test.test", "pw");
        user.setId(1L);
        Trip trip = new Trip();
        trip.setId(tripId);
        trip.setOwner(user);
        trip.setToken(token);
        trip.setTokenExpiration(LocalDateTime.now().minusMinutes(60));

        Mockito.when(tripRepository.findByToken(token)).thenReturn(Optional.of(trip));

        assertThrows(InvalidInviteTokenException.class, () -> tripService.processInviteToken(token));
    }
}
