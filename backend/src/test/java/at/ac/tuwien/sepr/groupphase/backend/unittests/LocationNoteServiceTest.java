package at.ac.tuwien.sepr.groupphase.backend.unittests;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.note.NoteDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Location;
import at.ac.tuwien.sepr.groupphase.backend.entity.LocationType;
import at.ac.tuwien.sepr.groupphase.backend.entity.Note;
import at.ac.tuwien.sepr.groupphase.backend.entity.Trip;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.mapper.LocationMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.LocationRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.NoteService;
import at.ac.tuwien.sepr.groupphase.backend.service.TripNotificationsService;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.DocumentServiceImpl;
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

@ExtendWith(MockitoExtension.class)
public class LocationNoteServiceTest {

    private final LocationMapper locationMapper = Mappers.getMapper(LocationMapper.class);
    @Mock
    private LocationRepository locationRepository;
    @Mock
    private TripServiceImpl tripService;
    @Mock
    private DocumentServiceImpl documentService;
    @Mock
    private TripNotificationsService notificationsService;
    @Mock
    private NoteService noteService;
    @Mock
    private UserService userService;
    @InjectMocks
    private LocationServiceImpl locationService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        locationService =
            new LocationServiceImpl(locationRepository, locationMapper, tripService, notificationsService, documentService, noteService, userService);
    }

    @Test
    public void setNoteOfLocation_success() {
        NoteDto note = new NoteDto(1L, "This is a test-note");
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
        loc.setNote(new Note(1L, ""));
        Mockito.doNothing().when(tripService).checkGeneralAccess(1L);
        Mockito.when(locationRepository.findById(1L)).thenReturn(Optional.of(loc));
        Mockito.when(locationRepository.save(loc)).thenReturn(loc);

        NoteDto result = locationService.setNoteOfLocation(1L, note);

        Assertions.assertNotNull(result);
        Assertions.assertEquals("This is a test-note", result.content());
    }

    @Test
    public void setNoteOfLocation_accessDenied_failure() {
        NoteDto note = new NoteDto(1L, "This is a test-note");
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
        Mockito.doThrow(AccessDeniedException.class).when(tripService).checkGeneralAccess(1L);
        Mockito.when(locationRepository.findById(1L)).thenReturn(Optional.of(loc));

        Assertions.assertThrows(AccessDeniedException.class, () -> locationService.setNoteOfLocation(1L, note));
    }

    @Test
    public void setNoteOfLocation_locationNotFound_failure() {
        NoteDto note = new NoteDto(1L, "This is a test-note");
        Mockito.when(locationRepository.findById(1L)).thenReturn(Optional.empty());
        Assertions.assertThrows(NotFoundException.class, () -> locationService.setNoteOfLocation(1L, note));
    }

    @Test
    public void getNoteOfLocation_success() {
        NoteDto note = new NoteDto(1L, "This is a test-note");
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
        loc.setNote(new Note(note.content()));
        Mockito.doNothing().when(tripService).checkGeneralAccess(1L);
        Mockito.when(locationRepository.findById(1L)).thenReturn(Optional.of(loc));

        NoteDto result = locationService.getNoteOfLocation(1L);

        Assertions.assertNotNull(result);
        Assertions.assertEquals("This is a test-note", result.content());
    }

    @Test
    public void getNoteOfLocation_accessDenied_failure() {
        NoteDto note = new NoteDto(1L, "This is a test-note");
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
        loc.setNote(new Note(note.content()));
        Mockito.doThrow(AccessDeniedException.class).when(tripService).checkGeneralAccess(1L);
        Mockito.when(locationRepository.findById(1L)).thenReturn(Optional.of(loc));

        Assertions.assertThrows(AccessDeniedException.class, () -> locationService.getNoteOfLocation(1L));
    }

    @Test
    public void getNoteOfLocation_locationNotFound_failure() {
        Mockito.when(locationRepository.findById(1L)).thenReturn(Optional.empty());
        Assertions.assertThrows(NotFoundException.class, () -> locationService.getNoteOfLocation(1L));
    }
}
