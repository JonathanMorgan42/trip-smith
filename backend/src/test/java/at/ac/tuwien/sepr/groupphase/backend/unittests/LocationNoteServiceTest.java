package at.ac.tuwien.sepr.groupphase.backend.unittests;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NoteDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Location;
import at.ac.tuwien.sepr.groupphase.backend.entity.LocationType;
import at.ac.tuwien.sepr.groupphase.backend.entity.Trip;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.mapper.LocationMapper;
import at.ac.tuwien.sepr.groupphase.backend.mapper.TripMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.LocationRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.LocationServiceImpl;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.TripServiceImpl;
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

import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
public class LocationNoteServiceTest {

    @Mock
    private LocationRepository locationRepository;

    @Mock
    private TripServiceImpl tripService;

    @InjectMocks
    private LocationServiceImpl locationService;

    private final LocationMapper locationMapper = Mappers.getMapper(LocationMapper.class);;
    private final TripMapper tripMapper = Mappers.getMapper(TripMapper.class);


    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        locationService = new LocationServiceImpl(locationRepository, locationMapper, tripMapper, tripService);
    }

    @Test
    public void setNoteOfLocation_success(){
        NoteDto note = new NoteDto("This is a test-note");
        Trip trip = new Trip("test", LocalDate.of(2222, 2, 2), LocalDate.of(2222, 2, 5));
        trip.setId(1L);
        double sampleLatitude = 1.337;
        double sampleLongitude = 420.69;
        Location loc = new Location();
        loc.setId(1L);
        loc.setCountry("test");
        loc.setCity("test");
        loc.setType(LocationType.PLACE);
        loc.setLatitude(sampleLatitude);
        loc.setLongitude(sampleLongitude);
        loc.setPostalCode("test");
        loc.setTrip(trip);
        Mockito.when(tripService.hasGeneralAccess(any(Trip.class))).thenReturn(true);
        Mockito.when(locationRepository.findById(1L)).thenReturn(Optional.of(loc));
        Mockito.when(locationRepository.save(loc)).thenReturn(loc);

        NoteDto result = locationService.setNoteOfLocation(1L, note);

        Assertions.assertNotNull(result);
        Assertions.assertEquals("This is a test-note", result.content());
    }

    @Test
    public void setNoteOfLocation_accessDenied_failure(){
        NoteDto note = new NoteDto("This is a test-note");
        Trip trip = new Trip("test", LocalDate.of(2222, 2, 2), LocalDate.of(2222, 2, 5));
        trip.setId(1L);
        double sampleLatitude = 1.337;
        double sampleLongitude = 420.69;
        Location loc = new Location();
        loc.setId(1L);
        loc.setCountry("test");
        loc.setCity("test");
        loc.setType(LocationType.PLACE);
        loc.setLatitude(sampleLatitude);
        loc.setLongitude(sampleLongitude);
        loc.setPostalCode("test");
        loc.setTrip(trip);
        Mockito.when(tripService.hasGeneralAccess(any(Trip.class))).thenReturn(false);
        Mockito.when(locationRepository.findById(1L)).thenReturn(Optional.of(loc));

        Assertions.assertThrows(AccessDeniedException.class, () -> locationService.setNoteOfLocation(1L, note));
    }

    @Test
    public void setNoteOfLocation_locationNotFound_failure(){
        NoteDto note = new NoteDto("This is a test-note");
        Trip trip = new Trip("test", LocalDate.of(2222, 2, 2), LocalDate.of(2222, 2, 5));
        trip.setId(1L);
        double sampleLatitude = 1.337;
        double sampleLongitude = 420.69;
        Location loc = new Location();
        loc.setId(1L);
        loc.setCountry("test");
        loc.setCity("test");
        loc.setType(LocationType.PLACE);
        loc.setLatitude(sampleLatitude);
        loc.setLongitude(sampleLongitude);
        loc.setPostalCode("test");
        loc.setTrip(trip);
        Mockito.when(locationRepository.findById(1L)).thenReturn(Optional.empty());
        Assertions.assertThrows(NotFoundException.class, () -> locationService.setNoteOfLocation(1L, note));
    }

    @Test
    public void getNoteOfLocation_success(){
        NoteDto note = new NoteDto("This is a test-note");
        Trip trip = new Trip("test", LocalDate.of(2222, 2, 2), LocalDate.of(2222, 2, 5));
        trip.setId(1L);
        double sampleLatitude = 1.337;
        double sampleLongitude = 420.69;
        Location loc = new Location();
        loc.setId(1L);
        loc.setCountry("test");
        loc.setCity("test");
        loc.setType(LocationType.PLACE);
        loc.setLatitude(sampleLatitude);
        loc.setLongitude(sampleLongitude);
        loc.setPostalCode("test");
        loc.setTrip(trip);
        loc.setNote(note.content());
        Mockito.when(tripService.hasGeneralAccess(any(Trip.class))).thenReturn(true);
        Mockito.when(locationRepository.findById(1L)).thenReturn(Optional.of(loc));

        NoteDto result = locationService.getNoteOfLocation(1L);

        Assertions.assertNotNull(result);
        Assertions.assertEquals("This is a test-note", result.content());
    }

    @Test
    public void getNoteOfLocation_accessDenied_failure(){
        NoteDto note = new NoteDto("This is a test-note");
        Trip trip = new Trip("test", LocalDate.of(2222, 2, 2), LocalDate.of(2222, 2, 5));
        trip.setId(1L);
        double sampleLatitude = 1.337;
        double sampleLongitude = 420.69;
        Location loc = new Location();
        loc.setId(1L);
        loc.setCountry("test");
        loc.setCity("test");
        loc.setType(LocationType.PLACE);
        loc.setLatitude(sampleLatitude);
        loc.setLongitude(sampleLongitude);
        loc.setPostalCode("test");
        loc.setTrip(trip);
        loc.setNote(note.content());
        Mockito.when(tripService.hasGeneralAccess(any(Trip.class))).thenReturn(false);
        Mockito.when(locationRepository.findById(1L)).thenReturn(Optional.of(loc));

        Assertions.assertThrows(AccessDeniedException.class, () -> locationService.getNoteOfLocation(1L));
    }

    @Test
    public void getNoteOfLocation_locationNotFound_failure(){
        NoteDto note = new NoteDto("This is a test-note");
        Trip trip = new Trip("test", LocalDate.of(2222, 2, 2), LocalDate.of(2222, 2, 5));
        trip.setId(1L);
        double sampleLatitude = 1.337;
        double sampleLongitude = 420.69;
        Location loc = new Location();
        loc.setId(1L);
        loc.setCountry("test");
        loc.setCity("test");
        loc.setType(LocationType.PLACE);
        loc.setLatitude(sampleLatitude);
        loc.setLongitude(sampleLongitude);
        loc.setPostalCode("test");
        loc.setTrip(trip);
        loc.setNote(note.content());
        Mockito.when(locationRepository.findById(1L)).thenReturn(Optional.empty());
        Assertions.assertThrows(NotFoundException.class, () -> locationService.getNoteOfLocation(1L));
    }
}
