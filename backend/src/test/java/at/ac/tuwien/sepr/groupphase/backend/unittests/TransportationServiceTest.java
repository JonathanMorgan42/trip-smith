package at.ac.tuwien.sepr.groupphase.backend.unittests;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.googleroutes.GoogleRoutesResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.transportation.TransportationCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.transportation.TransportationDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.transportation.TransportationUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.GasType;
import at.ac.tuwien.sepr.groupphase.backend.entity.Location;
import at.ac.tuwien.sepr.groupphase.backend.entity.LocationType;
import at.ac.tuwien.sepr.groupphase.backend.entity.Note;
import at.ac.tuwien.sepr.groupphase.backend.entity.Transportation;
import at.ac.tuwien.sepr.groupphase.backend.entity.TransportationMode;
import at.ac.tuwien.sepr.groupphase.backend.entity.Trip;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.mapper.TransportationMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.TransportationRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.GoogleRoutesService;
import at.ac.tuwien.sepr.groupphase.backend.service.LocationService;
import at.ac.tuwien.sepr.groupphase.backend.service.TripNotificationsService;
import at.ac.tuwien.sepr.groupphase.backend.service.TripService;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.TransportationServiceImpl;
import at.ac.tuwien.sepr.groupphase.backend.utils.TransportationBuilders;
import at.ac.tuwien.sepr.groupphase.backend.utils.TripBuilders;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ActiveProfiles({"test"})
@ExtendWith(MockitoExtension.class)
public class TransportationServiceTest {

    @Mock
    private TransportationRepository transportationRepository;

    @Mock
    private TripService tripService;

    @Mock
    private LocationService locationService;

    @Mock
    private TransportationMapper transportationMapper;

    @Mock
    private TripNotificationsService notificationsService;

    @Mock
    private GoogleRoutesService googleRoutesService;

    @InjectMocks
    private TransportationServiceImpl transportationService;

    private TransportationCreateDto createSampleTransportationCreateDto(TransportationMode mode) {
        return new TransportationCreateDto(
            2L,
            mode,
            "Vienna, Austria",
            "Salzburg, Austria",
            new BigDecimal("45.50"),
            new BigDecimal("1.45"),
            GasType.GASOLINE,
            LocalDateTime.of(2025, 6, 10, 9, 0),
            LocalDateTime.of(2025, 6, 10, 11, 30),
            false,
            false,
            false
        );
    }

    private TransportationDto createSampleTransportationDto(long id, long tripId, TransportationMode mode) {
        return new TransportationDto(id, tripId, 2L,
            mode, "encodedPolylineData123", 15000, 1800, "Vienna, Austria", "Salzburg, Austria",
            new BigDecimal("45.50"), new BigDecimal("1.45"), GasType.GASOLINE,
            LocalDateTime.of(2025, 6, 10, 9, 0), LocalDateTime.of(2025, 6, 10, 11, 30),
            false, false, false);
    }

    private Transportation createSampleTransportation(long id, Trip trip, TransportationMode mode, Location city) {
        return new Transportation(id, trip, city, mode, "encodedPolylineData123", 15000, 1800, "Vienna, Austria", "Salzburg, Austria",
            new BigDecimal("45.50"), new BigDecimal("1.45"), GasType.GASOLINE,
            LocalDateTime.of(2025, 6, 10, 9, 0), LocalDateTime.of(2025, 6, 10, 11, 30),
            false, false, false, new Note());
    }

    private void setupGoogleRoutesMocking(TransportationMode mode) {
        GoogleRoutesResponseDto mockResponse;

        if (mode == TransportationMode.DRIVE) {
            mockResponse = TransportationBuilders.defaultGoogleRoutesResponseDrive().build();
        } else {
            mockResponse = TransportationBuilders.defaultGoogleRoutesResponseNonDrive().build();
        }

        when(googleRoutesService.getRoute(any(), any(), any(), any(), any(), any(), any())).thenReturn(mockResponse);
        when(googleRoutesService.getEncodedPolyline(any())).thenReturn("encodedPolylineData123");
        when(googleRoutesService.getDurationSeconds(any())).thenReturn(1800);
        when(googleRoutesService.getDistanceMeters(any())).thenReturn(15000);

        if (mode == TransportationMode.DRIVE) {
            when(googleRoutesService.calculateEstimatedCost(any(), any())).thenReturn(new BigDecimal("45.50"));
        }
    }

    static Stream<Arguments> provideTransportationModes() {
        return Stream.of(
            Arguments.of(TransportationMode.DRIVE),
            Arguments.of(TransportationMode.WALK),
            Arguments.of(TransportationMode.TRANSIT),
            Arguments.of(TransportationMode.FLIGHT),
            Arguments.of(TransportationMode.BICYCLE)
        );
    }

    @ParameterizedTest
    @MethodSource("provideTransportationModes")
    public void createTransportation_withValidTransportationMode_returnsCreatedDto(TransportationMode mode) {
        Long tripId = 1L;
        Long cityId = 2L;
        TransportationCreateDto createDto = createSampleTransportationCreateDto(mode);

        Trip trip = new Trip("Test Trip", LocalDate.of(2025, 6, 10), LocalDate.of(2025, 6, 15));
        trip.setId(tripId);

        Location city = new Location();
        city.setId(cityId);
        city.setType(LocationType.CITY);

        Transportation transportationToSave = new Transportation();
        transportationToSave.setTransportationMode(TransportationMode.DRIVE);
        transportationToSave.setFuelPrice(new BigDecimal("45.50"));

        Transportation savedTransportation = new Transportation();
        savedTransportation.setId(100L);
        savedTransportation.setTrip(trip);
        savedTransportation.setCity(city);

        TransportationDto expectedDto = createSampleTransportationDto(100L, tripId, mode);

        when(transportationMapper.transportationCreateDtoToEntity(createDto)).thenReturn(transportationToSave);
        when(tripService.getTripEntityById(tripId)).thenReturn(trip);
        when(locationService.getLocationEntityById(cityId)).thenReturn(city);
        when(transportationRepository.save(any(Transportation.class))).thenReturn(savedTransportation);
        when(transportationMapper.entityToTransportationDto(savedTransportation)).thenReturn(expectedDto);

        if (mode == TransportationMode.DRIVE || mode == TransportationMode.WALK ||
            mode == TransportationMode.TRANSIT || mode == TransportationMode.BICYCLE) {
            setupGoogleRoutesMocking(mode);
        }

        TransportationDto result = transportationService.createTransportation(tripId, createDto);

        assertNotNull(result);
        assertEquals(expectedDto, result);
    }

    @Test
    public void createTransportation_withoutTripId_throwsException() {
        TransportationCreateDto createDto = createSampleTransportationCreateDto(TransportationMode.DRIVE);

        assertThrows(Exception.class, () -> transportationService.createTransportation(null, createDto));
    }

    @Test
    public void createTransportation_whenTripNotFound_throwsNotFoundException() {
        Long nonExistentTripId = 999L;
        TransportationCreateDto createDto = createSampleTransportationCreateDto(TransportationMode.DRIVE);
        Transportation transportationToCreate = new Transportation();

        when(transportationMapper.transportationCreateDtoToEntity(createDto)).thenReturn(transportationToCreate);
        when(tripService.getTripEntityById(nonExistentTripId)).thenThrow(new NotFoundException("Trip not found"));

        assertThrows(NotFoundException.class, () -> transportationService.createTransportation(nonExistentTripId, createDto));
    }

    @Test
    public void createTransportation_whenRepositorySaveFails_throwsRuntimeException() {
        Long tripId = 1L;
        Long cityId = 2L;
        TransportationCreateDto createDto = createSampleTransportationCreateDto(TransportationMode.DRIVE);

        Trip trip = new Trip();
        trip.setId(tripId);
        Location city = new Location();
        city.setId(cityId);
        city.setType(LocationType.CITY);
        Transportation transportationToCreate = new Transportation();

        when(transportationMapper.transportationCreateDtoToEntity(createDto)).thenReturn(transportationToCreate);
        when(tripService.getTripEntityById(tripId)).thenReturn(trip);
        when(locationService.getLocationEntityById(cityId)).thenReturn(city);
        when(transportationRepository.save(any(Transportation.class))).thenThrow(new RuntimeException("Database error"));

        RuntimeException exception = assertThrows(RuntimeException.class,
            () -> transportationService.createTransportation(tripId, createDto));
        assertEquals("Failed to create transportation", exception.getMessage());
    }

    @Test
    public void deleteTransportation_success() {
        Long id = 1L;
        Trip t = TripBuilders.defaultTrip().build();
        Transportation transportation = createSampleTransportation(id, t, TransportationMode.DRIVE, Location.builder().type(LocationType.CITY).build());
        Mockito.when(transportationRepository.findById(id)).thenReturn(Optional.of(transportation));

        assertDoesNotThrow(() -> transportationService.deleteTransportation(id));
    }

    @Test
    public void deleteTransportation_whenNotPrivileged_throwsAccessDeniedException() {
        Long id = 1L;
        Trip t = TripBuilders.defaultTrip().build();
        Transportation transportation = createSampleTransportation(id, t, TransportationMode.DRIVE, Location.builder().type(LocationType.CITY).build());
        Mockito.when(transportationRepository.findById(id)).thenReturn(Optional.of(transportation));
        Mockito.doThrow(AccessDeniedException.class).when(tripService).checkGeneralAccess(t.getId());

        assertThrows(AccessDeniedException.class, () -> transportationService.deleteTransportation(id));
    }

    @Test
    public void createTransportation_withNullCityId_throwsException() {
        Long tripId = 1L;
        TransportationCreateDto createDto = new TransportationCreateDto(
            null,
            TransportationMode.DRIVE,
            "Vienna, Austria",
            "Salzburg, Austria",
            new BigDecimal("45.50"),
            new BigDecimal("1.45"),
            GasType.GASOLINE,
            LocalDateTime.of(2025, 6, 10, 9, 0),
            LocalDateTime.of(2025, 6, 10, 11, 30),
            false, false, false
        );

        assertThrows(Exception.class, () -> transportationService.createTransportation(tripId, createDto));
    }

    @Test
    public void createTransportation_withoutCityId_throwsNotFoundException() {
        Long tripId = 1L;
        Long nonExistentCityId = 999L;
        TransportationCreateDto createDto = new TransportationCreateDto(
            nonExistentCityId,
            TransportationMode.DRIVE,
            "Vienna, Austria",
            "Salzburg, Austria",
            new BigDecimal("45.50"),
            new BigDecimal("1.45"),
            GasType.GASOLINE,
            LocalDateTime.of(2025, 6, 10, 9, 0),
            LocalDateTime.of(2025, 6, 10, 11, 30),
            false, false, false
        );

        Trip trip = new Trip("Test Trip", LocalDate.of(2025, 6, 10), LocalDate.of(2025, 6, 15));
        Transportation transportationToCreate = new Transportation();

        when(transportationMapper.transportationCreateDtoToEntity(createDto)).thenReturn(transportationToCreate);
        when(tripService.getTripEntityById(tripId)).thenReturn(trip);
        when(locationService.getLocationEntityById(nonExistentCityId)).thenThrow(new NotFoundException("City not found"));

        assertThrows(NotFoundException.class, () -> transportationService.createTransportation(tripId, createDto));
    }

    @Test
    public void updateTransportation_success() {
        Long id = 1L;
        Trip trip = TripBuilders.defaultTrip().build();
        Location city = Location.builder()
            .id(1L)
            .city("Test City")
            .type(LocationType.CITY)
            .build();
        Transportation existingTransportation = createSampleTransportation(id, trip, TransportationMode.DRIVE, city);
        TransportationUpdateDto updateDto = new TransportationUpdateDto(
            city.getId(),
            TransportationMode.DRIVE,
            "Updated Origin",
            "Updated Destination",
            new BigDecimal("50.00"),
            new BigDecimal("1.50"),
            GasType.DIESEL,
            LocalDateTime.of(2025, 6, 10, 10, 0),
            LocalDateTime.of(2025, 6, 10, 12, 30),
            true, true, true
        );

        when(locationService.getLocationEntityById(city.getId())).thenReturn(city);
        when(transportationMapper.transportationUpdateDtoToEntity(updateDto)).thenReturn(existingTransportation);
        when(transportationRepository.save(any(Transportation.class))).thenReturn(existingTransportation);
        when(transportationRepository.findById(id)).thenReturn(Optional.of(existingTransportation));
        setupGoogleRoutesMocking(TransportationMode.DRIVE);

        assertDoesNotThrow(() -> transportationService.updateTransportation(id, updateDto));
    }

    @Test
    public void updateTransportation_withNonExistentId_throwsNotFoundException() {
        Long nonExistentId = 999L;
        TransportationUpdateDto updateDto = new TransportationUpdateDto(
            nonExistentId,
            TransportationMode.DRIVE,
            "Origin",
            "Destination",
            new BigDecimal("50.00"),
            new BigDecimal("1.50"),
            GasType.DIESEL,
            LocalDateTime.of(2025, 6, 10, 10, 0),
            LocalDateTime.of(2025, 6, 10, 12, 30),
            false, false, false
        );

        when(transportationRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> transportationService.updateTransportation(nonExistentId, updateDto));
    }

    @Test
    public void updateTransportation_withoutPermission_throwsAccessDeniedException() {
        Long id = 1L;

        Trip trip = TripBuilders.defaultTrip().id(id).build();
        Location city = Location.builder()
            .id(1L)
            .city("Test City")
            .type(LocationType.CITY)
            .build();
        Transportation transportation = new Transportation(id, trip, city, TransportationMode.DRIVE, "encoded", 0, 0, "", "",
            new BigDecimal("50.00"), new BigDecimal("1.50"), GasType.DIESEL,
            LocalDateTime.of(2025, 6, 10, 10, 0), LocalDateTime.of(2025, 6, 10, 12, 30),
            false, false, false, new Note());

        TransportationUpdateDto updateDto = new TransportationUpdateDto(
            city.getId(),
            TransportationMode.DRIVE,
            "Origin",
            "Destination",
            new BigDecimal("50.00"),
            new BigDecimal("1.50"),
            GasType.DIESEL,
            LocalDateTime.of(2025, 6, 10, 10, 0),
            LocalDateTime.of(2025, 6, 10, 12, 30),
            false, false, false
        );

        when(transportationRepository.findById(id)).thenReturn(Optional.of(transportation));
        Mockito.doThrow(AccessDeniedException.class).when(tripService).checkGeneralAccess(id);

        assertThrows(AccessDeniedException.class, () -> transportationService.updateTransportation(id, updateDto));
    }
}