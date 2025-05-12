package at.ac.tuwien.sepr.groupphase.backend.unittests;

import at.ac.tuwien.sepr.groupphase.backend.entity.Trip;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.repository.TripRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.TripServiceImpl;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
public class TripServiceTest {

//    @Mock
//    private TripRepository tripRepository;
//
//    @Mock
//    private Validator validator;
//
//    @Mock
//    private UserService userService;
//
//    @Mock
//    private Authentication authentication;
//
//    @InjectMocks
//    private TripServiceImpl tripService;
//
//    @Test
//    public void createTrip_success() {
//
//        LocalDate startDate = LocalDate.now();
//        LocalDate endDate = startDate.plusDays(5);
//        Trip trip = new Trip();
//        trip.setName("Test Trip");
//        trip.setStartDate(startDate);
//        trip.setEndDate(endDate);
//        SecurityContextHolder.getContext().setAuthentication(authentication);
//        Mockito.when(authentication.getName()).thenReturn("test@test.test");
//        Mockito.when(userService.findUserByEmail("test@test.test")).thenReturn(new User("test", "test@test.test", "secret"));
//
//        Trip savedTrip = new Trip();
//        savedTrip.setId(1L);
//        savedTrip.setName("Test Trip");
//        savedTrip.setStartDate(startDate);
//        savedTrip.setEndDate(endDate);
//
//        Mockito.when(tripRepository.save(any(Trip.class))).thenReturn(savedTrip);
//        Mockito.when(validator.validate(any(Trip.class))).thenReturn(new HashSet<>());
//
//        Trip result = tripService.createTrip(trip);
//
//        assertNotNull(result);
//        assertEquals(1L, result.getId());
//        assertEquals("Test Trip", result.getName());
//        assertEquals(startDate, result.getStartDate());
//        assertEquals(endDate, result.getEndDate());
//    }
//
//    @Test
//    public void createTrip_nullTrip_throwsException() {
//        SecurityContextHolder.getContext().setAuthentication(authentication);
//        Mockito.when(authentication.getName()).thenReturn("test@test.test");
//        Mockito.when(userService.findUserByEmail("test@test.test")).thenReturn(new User("test", "test@test.test", "secret"));
//        assertThrows(ValidationException.class, () -> tripService.createTrip(null));
//    }
//
//    @Test
//    public void createTrip_invalidDates_throwsException() {
//
//        LocalDate startDate = LocalDate.now();
//        LocalDate endDate = startDate.minusDays(1);
//        Trip trip = new Trip();
//        trip.setName("Test Trip");
//        trip.setStartDate(startDate);
//        trip.setEndDate(endDate);
//        Mockito.when(validator.validate(any(Trip.class))).thenReturn(new HashSet<>());
//        SecurityContextHolder.getContext().setAuthentication(authentication);
//        Mockito.when(authentication.getName()).thenReturn("test@test.test");
//        Mockito.when(userService.findUserByEmail("test@test.test")).thenReturn(new User("test", "test@test.test", "secret"));
//
//        assertThrows(ValidationException.class, () -> tripService.createTrip(trip));
//    }
//
//    @Test
//    public void getTripById_success() {
//
//        Long tripId = 1L;
//        Trip trip = new Trip();
//        trip.setId(tripId);
//        trip.setName("Test Trip");
//        trip.setStartDate(LocalDate.now());
//        trip.setEndDate(LocalDate.now().plusDays(5));
//
//        Mockito.when(tripRepository.findById(tripId)).thenReturn(Optional.of(trip));
//
//        Trip result = tripService.getTripById(tripId);
//
//        assertNotNull(result);
//        assertEquals(tripId, result.getId());
//        assertEquals("Test Trip", result.getName());
//    }
//
//    @Test
//    public void getTripById_nullId_throwsException() {
//        assertThrows(IllegalArgumentException.class, () -> tripService.getTripById(null));
//    }
//
//    @Test
//    public void createTrip_emptyName_throwsException() {
//        Trip trip = new Trip();
//        trip.setName("");
//        trip.setStartDate(LocalDate.now());
//        trip.setEndDate(LocalDate.now().plusDays(5));
//        Mockito.when(validator.validate(any(Trip.class))).thenReturn(new HashSet<>());
//
//        assertThrows(ValidationException.class, () -> tripService.createTrip(trip));
//    }

}