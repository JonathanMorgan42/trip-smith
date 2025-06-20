package at.ac.tuwien.sepr.groupphase.backend.unittests;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.note.NoteDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Note;
import at.ac.tuwien.sepr.groupphase.backend.entity.Trip;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.mapper.TripMapper;
import at.ac.tuwien.sepr.groupphase.backend.mapper.UserMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.TripRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.LocationService;
import at.ac.tuwien.sepr.groupphase.backend.service.TripNotificationsService;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.TripServiceImpl;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Assertions;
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

import java.time.LocalDate;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class TripNoteServiceTest {
    @Mock
    TripRepository tripRepository;
    @Mock
    UserService userService;
    @Mock
    LocationService locationService;
    @Mock
    UserMapper userMapper;

    @Mock
    TripNotificationsService notificationsService;

    private final TripMapper tripMapper = Mappers.getMapper(TripMapper.class);

    @InjectMocks
    TripServiceImpl tripService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        tripService = new TripServiceImpl(tripRepository, userService, tripMapper, locationService, userMapper, notificationsService);
    }

    @Test
    public void createNoteForTrip_success() {
        User user = new User("test", "test@test.test", "pw");
        user.setId(1L);
        Trip trip = new Trip("Trip", LocalDate.of(2222, 12, 12), LocalDate.of(2222, 12, 12));
        trip.setOwner(user);
        trip.setId(-1L);
        trip.setNote(new Note());
        Mockito.when(tripRepository.findById(-1L)).thenReturn(Optional.of(trip));
        Mockito.when(tripRepository.save(trip)).thenReturn(trip);
        Mockito.when(userService.getCurrentUser()).thenReturn(user);
        NoteDto createDto = new NoteDto(1L,"This is a test-message");
        NoteDto result = tripService.setNoteForTrip(-1L, createDto);

        Assertions.assertNotNull(result);
        Assertions.assertEquals("This is a test-message", result.content());
    }

    @Test
    public void createNoteForTrip_validateInput_failure() {
        Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
        NoteDto createDto = new NoteDto(1L, "test".repeat(10000));
        Assertions.assertFalse(validator.validate(createDto).isEmpty());
    }

    @Test
    public void createNoteForTrip_idIsNull_failure() throws Exception {
        NoteDto createDto = new NoteDto(1L,"This is a test-message");
        Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
        Assertions.assertFalse(validator.forExecutables().validateParameters(
            tripService,
            TripServiceImpl.class.getMethod("setNoteForTrip", Long.class, NoteDto.class),
            new Object[] {null, createDto}
        ).isEmpty());
    }

    @Test
    public void createNoteForTrip_tripNotFound_failure() {
        Mockito.when(tripRepository.findById(-1L)).thenReturn(Optional.empty());
        NoteDto createDto = new NoteDto(1L,"This is a test-message");

        Assertions.assertThrows(NotFoundException.class, () -> tripService.setNoteForTrip(-1L, createDto));
    }

    @Test
    public void createNoteForTrip_accessDenied_failure() {
        User user = new User("test", "test@test.test", "pw");
        user.setId(1L);
        User user2 = new User("test", "test@test.test", "pw");
        user2.setId(2L);
        Trip trip = new Trip("Trip", LocalDate.of(2222, 12, 12), LocalDate.of(2222, 12, 12));
        trip.setOwner(user2);
        trip.setId(-1L);
        trip.setNote( new Note("Already set message"));
        Mockito.when(tripRepository.findById(-1L)).thenReturn(Optional.of(trip));
        Mockito.when(userService.getCurrentUser()).thenReturn(user);
        NoteDto createDto = new NoteDto(1L, "This is a test-message");

        Assertions.assertThrows(AccessDeniedException.class, () -> tripService.setNoteForTrip(-1L, createDto));
    }

    @Test
    public void getNoteOfTrip_success() {
        User user = new User("test", "test@test.test", "pw");
        user.setId(1L);
        Trip trip = new Trip("Trip", LocalDate.of(2222, 12, 12), LocalDate.of(2222, 12, 12));
        trip.setOwner(user);
        trip.setNote(new Note("This is a test-message"));
        trip.setId(-1L);
        Mockito.when(tripRepository.findById(-1L)).thenReturn(Optional.of(trip));
        Mockito.when(userService.getCurrentUser()).thenReturn(user);
        NoteDto result = tripService.getNoteOfTrip(-1L);
        Assertions.assertNotNull(result);
        Assertions.assertEquals("This is a test-message", result.content());
    }

    @Test
    public void getNoteOfTrip_noteIsNull_success() {
        User user = new User("test", "test@test.test", "pw");
        user.setId(1L);
        Trip trip = new Trip("Trip", LocalDate.of(2222, 12, 12), LocalDate.of(2222, 12, 12));
        trip.setOwner(user);
        trip.setId(-1L);
        Mockito.when(tripRepository.findById(-1L)).thenReturn(Optional.of(trip));
        Mockito.when(userService.getCurrentUser()).thenReturn(user);
        NoteDto result = tripService.getNoteOfTrip(-1L);
        Assertions.assertNotNull(result);
        Assertions.assertNull(result.content());
    }

    @Test
    public void getNoteOfTrip_accessDenied_failure() {
        User user = new User("test", "test@test.test", "pw");
        user.setId(1L);
        User user2 = new User("test", "test@test.test", "pw");
        user2.setId(2L);
        Trip trip = new Trip("Trip", LocalDate.of(2222, 12, 12), LocalDate.of(2222, 12, 12));
        trip.setOwner(user);
        trip.setNote( new Note("This is a test-message"));
        trip.setId(-1L);
        Mockito.when(tripRepository.findById(-1L)).thenReturn(Optional.of(trip));
        Mockito.when(userService.getCurrentUser()).thenReturn(user2);
        Assertions.assertThrows(AccessDeniedException.class, () -> tripService.getNoteOfTrip(-1L));
    }

    @Test
    public void getNoteOfTrip_tripNotFound_failure() {
        Mockito.when(tripRepository.findById(-1L)).thenReturn(Optional.empty());
        Assertions.assertThrows(NotFoundException.class, () -> tripService.getNoteOfTrip(-1L));
    }
}
