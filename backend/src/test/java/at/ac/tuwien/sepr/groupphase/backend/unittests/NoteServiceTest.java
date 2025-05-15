package at.ac.tuwien.sepr.groupphase.backend.unittests;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NoteCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NoteDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Trip;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.mapper.NoteMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.TripRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.NoteServiceImpl;
import jakarta.validation.Validation;
import jakarta.validation.ValidationException;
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
public class NoteServiceTest {
    @Mock
    TripRepository tripRepository;
    @Mock
    UserService userService;

    private final NoteMapper noteMapper = Mappers.getMapper(NoteMapper.class);

    @InjectMocks
    NoteServiceImpl noteService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        noteService = new NoteServiceImpl(noteMapper, tripRepository, userService);
    }

    @Test
    public void createNoteForTrip_success() {
        User user = new User("test", "test@test.test", "pw");
        user.setId(1L);
        Trip trip = new Trip("Trip", LocalDate.of(2222, 12, 12), LocalDate.of(2222, 12, 12));
        trip.setOwner(user);
        trip.setId(-1L);
        Mockito.when(tripRepository.findById(-1L)).thenReturn(Optional.of(trip));
        Mockito.when(tripRepository.save(trip)).thenReturn(trip);
        Mockito.when(userService.getCurrentUser()).thenReturn(user);
        NoteCreateDto createDto = new NoteCreateDto("This is a test-message");
        NoteDetailDto result = noteService.createNoteForTrip(-1L, createDto);

        Assertions.assertNotNull(result);
        Assertions.assertEquals(-1L, result.id());
        Assertions.assertEquals("This is a test-message", result.content());
    }

    @Test
    public void createNoteForTrip_validateInput_failure() {
        Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
        NoteCreateDto createDto = new NoteCreateDto("test".repeat(10000));
        Assertions.assertFalse(validator.validate(createDto).isEmpty());
    }

    @Test
    public void createNoteForTrip_noteAlreadyExists_failure() {
        User user = new User("test", "test@test.test", "pw");
        user.setId(1L);
        Trip trip = new Trip("Trip", LocalDate.of(2222, 12, 12), LocalDate.of(2222, 12, 12));
        trip.setOwner(user);
        trip.setId(-1L);
        trip.setNote("Already set message");
        Mockito.when(tripRepository.findById(-1L)).thenReturn(Optional.of(trip));
        Mockito.when(userService.getCurrentUser()).thenReturn(user);
        NoteCreateDto createDto = new NoteCreateDto("This is a test-message");

        Assertions.assertThrows(ValidationException.class, () -> noteService.createNoteForTrip(-1L, createDto));
    }

    @Test
    public void createNoteForTrip_idIsNull_failure() {
        NoteCreateDto createDto = new NoteCreateDto("This is a test-message");
        Assertions.assertThrows(ValidationException.class, () -> noteService.createNoteForTrip(null, createDto));
    }

    @Test
    public void createNoteForTrip_tripNotFound_failure() {
        Mockito.when(tripRepository.findById(-1L)).thenReturn(Optional.empty());
        NoteCreateDto createDto = new NoteCreateDto("This is a test-message");

        Assertions.assertThrows(NotFoundException.class, () -> noteService.createNoteForTrip(-1L, createDto));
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
        trip.setNote("Already set message");
        Mockito.when(tripRepository.findById(-1L)).thenReturn(Optional.of(trip));
        Mockito.when(userService.getCurrentUser()).thenReturn(user);
        NoteCreateDto createDto = new NoteCreateDto("This is a test-message");

        Assertions.assertThrows(AccessDeniedException.class, () -> noteService.createNoteForTrip(-1L, createDto));
    }
}
