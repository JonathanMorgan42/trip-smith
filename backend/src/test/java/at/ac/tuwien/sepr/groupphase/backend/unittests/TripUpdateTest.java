package at.ac.tuwien.sepr.groupphase.backend.unittests;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TripDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TripUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Trip;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.mapper.TripMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.TripRepository;
import jakarta.validation.Validator;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.TripServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.argThat;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Objects;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class TripUpdateTest {
//    @Mock
//    private UserService userService;
//
//    @Mock
//    private TripRepository tripRepository;
//
//    @Mock
//    private Authentication authentication;
//
//    @Mock
//    private TripMapper tripMapper;
//
//    @Mock
//    private Validator validator;
//
//    @InjectMocks
//    private TripServiceImpl tripService;
//
//    @Test
//    public void tripService_updateTrip_success() {
//        Long id = 1L;
//        Trip trip = new Trip("test", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 8));
//        User user = new User("test", "test", "test");
//        TripUpdateDto updateDto = new TripUpdateDto(id, "newTest", LocalDate.of(2027, 2, 8), LocalDate.of(2027, 4, 1));
//        Trip expectedTrip = new Trip("newTest", LocalDate.of(2027, 2, 8), LocalDate.of(2027, 4, 1));
//        trip.setId(id);
//        trip.setOwner(user);
//        expectedTrip.setId(id);
//        expectedTrip.setOwner(user);
//        TripDetailDto expectedDetailDto = new TripDetailDto(expectedTrip);
//
//        SecurityContextHolder.getContext().setAuthentication(authentication);
//
//        Mockito.when(tripRepository.findById(id)).thenReturn(Optional.of(trip));
//        Mockito.when(authentication.getName()).thenReturn("test@test.test");
//        Mockito.when(userService.findUserByEmail("test@test.test")).thenReturn(user);
//        Mockito.when(validator.validate(trip)).thenReturn(new HashSet<>());
//        Mockito.when(tripRepository.save(argThat(saveTrip -> Objects.equals(saveTrip.getId(), id)))).thenReturn(expectedTrip);
//        Mockito.when(tripMapper.entityToTripDetailDto(expectedTrip)).thenReturn(expectedDetailDto);
//        TripDetailDto result = tripService.updateTrip(updateDto);
//
//        assertEquals(id, result.getId());
//        assertEquals("newTest", result.getName());
//        assertEquals(LocalDate.of(2027, 2, 8), result.getStartDate());
//        assertEquals(LocalDate.of(2027, 4, 1), result.getEndDate());
//        assertEquals(user.getEmail(), result.getOwnerName());
//    }
//
//    @Test
//    public void tripService_updateTrip_userIsNotOwner() {
//        Long id = 1L;
//        Trip trip = new Trip("test", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 8));
//        User user = new User("test", "test", "test");
//        TripUpdateDto updateDto = new TripUpdateDto(id, "newTest", LocalDate.of(2027, 2, 8), LocalDate.of(2027, 4, 1));
//        trip.setId(id);
//        trip.setOwner(user);
//
//        SecurityContextHolder.getContext().setAuthentication(authentication);
//
//        Mockito.when(tripRepository.findById(id)).thenReturn(Optional.of(trip));
//        Mockito.when(authentication.getName()).thenReturn("test@test.test");
//        Mockito.when(userService.findUserByEmail("test@test.test")).thenReturn(new User("test2", "test@test.test", "secret"));
//
//        assertThrows(AccessDeniedException.class, () -> tripService.updateTrip(updateDto));
//    }
//
//    @Test
//    public void tripService_updateTrip_validationFails() {
//        Long id = 1L;
//        Trip trip = new Trip("test", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 8));
//        User user = new User("test", "test", "test");
//        TripUpdateDto updateDto = new TripUpdateDto(id, "", LocalDate.of(2012, 2, 8), LocalDate.of(2011, 4, 1));
//        trip.setId(id);
//        trip.setOwner(user);
//
//        SecurityContextHolder.getContext().setAuthentication(authentication);
//
//        Mockito.when(tripRepository.findById(id)).thenReturn(Optional.of(trip));
//        Mockito.when(authentication.getName()).thenReturn("test@test.test");
//        Mockito.when(userService.findUserByEmail("test@test.test")).thenReturn(user);
//        Mockito.when(validator.validate(trip)).thenReturn(new HashSet<>());
//        assertThrows(ValidationException.class, () ->tripService.updateTrip(updateDto));
//    }
}
