package at.ac.tuwien.sepr.groupphase.backend.unittests;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TripCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TripDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Trip;
import at.ac.tuwien.sepr.groupphase.backend.mapper.TripMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.TripRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.TripServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
public class TripServiceTest {

    @Mock
    private TripRepository tripRepository;

    @Mock
    private UserService userService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private TripServiceImpl tripService;

    @Mock
    private TripMapper tripMapper;

    @Test
    public void createTrip_success() {

        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(5);
        TripCreateDto tripCreateDto = new TripCreateDto("Test Trip", startDate, endDate);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        Trip savedTrip = new Trip();
        savedTrip.setId(1L);
        savedTrip.setName("Test Trip");
        savedTrip.setStartDate(startDate);
        savedTrip.setEndDate(endDate);

        Mockito.when(tripRepository.save(any(Trip.class))).thenReturn(savedTrip);

        Mockito.when(tripMapper.tripCreateDtoToEntity(tripCreateDto)).thenReturn(savedTrip);

        TripDetailDto tripDetailDto = new TripDetailDto(1L, "Test Trip", startDate, endDate, "");
        Mockito.when(tripMapper.entityToTripDetailDto(savedTrip)).thenReturn(tripDetailDto);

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

        TripDetailDto tripDetailDto = new TripDetailDto(tripId, trip.getName(), trip.getStartDate(), trip.getEndDate(), "");

        Mockito.when(tripRepository.findById(tripId)).thenReturn(Optional.of(trip));
        Mockito.when(tripMapper.entityToTripDetailDto(trip)).thenReturn(tripDetailDto);

        TripDetailDto result = tripService.getTripById(tripId);

        assertNotNull(result);
        assertEquals(tripId, result.id());
        assertEquals("Test Trip", result.name());
    }

    @Test
    public void getTripById_nullId_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> tripService.getTripById(null));
    }

    @Test
    public void createTrip_emptyName_throwsException() {
        TripCreateDto tripCreateDto = new TripCreateDto("", LocalDate.now(), LocalDate.now().plusDays(5));

        assertThrows(NullPointerException.class, () -> tripService.createTrip(tripCreateDto));
    }

}