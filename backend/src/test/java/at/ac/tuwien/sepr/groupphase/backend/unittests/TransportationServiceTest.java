package at.ac.tuwien.sepr.groupphase.backend.unittests;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.transportation.TransportationCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.transportation.TransportationDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.GasType;
import at.ac.tuwien.sepr.groupphase.backend.entity.Transportation;
import at.ac.tuwien.sepr.groupphase.backend.entity.TransportationMode;
import at.ac.tuwien.sepr.groupphase.backend.entity.Trip;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.mapper.TransportationMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.TransportationRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.TripService;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.TransportationServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class TransportationServiceTest {

    @Mock
    private TransportationRepository transportationRepository;

    @Mock
    private TripService tripService;

    @Mock
    private TransportationMapper transportationMapper;

    @InjectMocks
    private TransportationServiceImpl transportationService;

    @Test
    public void createTransportation_success() {
        // Given
        Long tripId = 1L;
        TransportationCreateDto createDto = new TransportationCreateDto(
            TransportationMode.DRIVE,
            "encodedPolylineData123",
            15000,
            1800,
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

        Trip trip = new Trip();
        trip.setId(tripId);
        trip.setName("Test Trip");
        trip.setStartDate(LocalDate.of(2025, 6, 10));
        trip.setEndDate(LocalDate.of(2025, 6, 15));

        Transportation transportationToCreate = new Transportation();
        transportationToCreate.setTransportationMode(TransportationMode.DRIVE);
        transportationToCreate.setEncodedPolyline("encodedPolylineData123");
        transportationToCreate.setDistanceMeters(15000);
        transportationToCreate.setDurationSeconds(1800);
        transportationToCreate.setStartAddress("Vienna, Austria");
        transportationToCreate.setEndAddress("Salzburg, Austria");
        transportationToCreate.setEstimatedCost(new BigDecimal("45.50"));
        transportationToCreate.setFuelPrice(new BigDecimal("1.45"));
        transportationToCreate.setGasType(GasType.GASOLINE);
        transportationToCreate.setDepartureTime(LocalDateTime.of(2025, 6, 10, 9, 0));
        transportationToCreate.setArrivalTime(LocalDateTime.of(2025, 6, 10, 11, 30));

        Transportation savedTransportation = new Transportation();
        savedTransportation.setId(100L);
        savedTransportation.setTrip(trip);
        savedTransportation.setTransportationMode(TransportationMode.DRIVE);
        savedTransportation.setEncodedPolyline("encodedPolylineData123");
        savedTransportation.setDistanceMeters(15000);
        savedTransportation.setDurationSeconds(1800);
        savedTransportation.setStartAddress("Vienna, Austria");
        savedTransportation.setEndAddress("Salzburg, Austria");
        savedTransportation.setEstimatedCost(new BigDecimal("45.50"));
        savedTransportation.setFuelPrice(new BigDecimal("1.45"));
        savedTransportation.setGasType(GasType.GASOLINE);
        savedTransportation.setDepartureTime(LocalDateTime.of(2025, 6, 10, 9, 0));
        savedTransportation.setArrivalTime(LocalDateTime.of(2025, 6, 10, 11, 30));

        TransportationDto expectedDto = new TransportationDto(
            "100",
            "1",
            TransportationMode.DRIVE,
            "encodedPolylineData123",
            15000,
            1800,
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

        when(transportationMapper.transportationCreateDtoToEntity(createDto)).thenReturn(transportationToCreate);
        when(tripService.getTripEntityById(tripId)).thenReturn(trip);
        when(transportationRepository.save(any(Transportation.class))).thenReturn(savedTransportation);
        when(transportationMapper.entityToTransportationDto(savedTransportation)).thenReturn(expectedDto);

        // When
        TransportationDto result = transportationService.createTransportation(tripId, createDto);

        // Then
        assertNotNull(result);
        assertEquals("100", result.id());
        assertEquals("1", result.tripId());
        assertEquals(TransportationMode.DRIVE, result.transportationMode());
        assertEquals("encodedPolylineData123", result.encodedPolyline());
        assertEquals(15000, result.distanceMeters());
        assertEquals(1800, result.durationSeconds());
        assertEquals("Vienna, Austria", result.startAddress());
        assertEquals("Salzburg, Austria", result.endAddress());
        assertEquals(new BigDecimal("45.50"), result.estimatedCost());
        assertEquals(new BigDecimal("1.45"), result.fuelPrice());
        assertEquals(GasType.GASOLINE, result.gasType());
        assertEquals(LocalDateTime.of(2025, 6, 10, 9, 0), result.departureTime());
        assertEquals(LocalDateTime.of(2025, 6, 10, 11, 30), result.arrivalTime());
        assertEquals(false, result.avoidTolls());
        assertEquals(false, result.avoidHighways());
        assertEquals(false, result.avoidFerries());
    }

    @Test
    public void createTransportation_nullTripId_throwsException() {
        // Given
        TransportationCreateDto createDto = new TransportationCreateDto(
            TransportationMode.DRIVE,
            "encodedPolylineData123",
            15000,
            1800,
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

        // When & Then
        assertThrows(Exception.class, () -> transportationService.createTransportation(null, createDto));
    }

    @Test
    public void createTransportation_tripNotFound_throwsNotFoundException() {
        // Given
        Long nonExistentTripId = 999L;
        TransportationCreateDto createDto = new TransportationCreateDto(
            TransportationMode.DRIVE,
            "encodedPolylineData123",
            15000,
            1800,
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

        Transportation transportationToCreate = new Transportation();
        when(transportationMapper.transportationCreateDtoToEntity(createDto)).thenReturn(transportationToCreate);
        when(tripService.getTripEntityById(nonExistentTripId)).thenThrow(new NotFoundException("Trip not found"));

        // When & Then
        assertThrows(NotFoundException.class, () -> transportationService.createTransportation(nonExistentTripId, createDto));
    }

    @Test
    public void createTransportation_repositorySaveFails_throwsRuntimeException() {
        // Given
        Long tripId = 1L;
        TransportationCreateDto createDto = new TransportationCreateDto(
            TransportationMode.DRIVE,
            "encodedPolylineData123",
            15000,
            1800,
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

        Trip trip = new Trip();
        trip.setId(tripId);

        Transportation transportationToCreate = new Transportation();
        when(transportationMapper.transportationCreateDtoToEntity(createDto)).thenReturn(transportationToCreate);
        when(tripService.getTripEntityById(tripId)).thenReturn(trip);
        when(transportationRepository.save(any(Transportation.class))).thenThrow(new RuntimeException("Database error"));

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class,
            () -> transportationService.createTransportation(tripId, createDto));
        assertEquals("Failed to create transportation", exception.getMessage());
    }

    @Test
    public void createTransportation_withMinimalData_success() {
        // Given
        Long tripId = 1L;
        TransportationCreateDto createDto = new TransportationCreateDto(
            TransportationMode.WALK,
            "minimalPolyline",
            1000,
            600,
            "Start Point",
            "End Point",
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null
        );

        Trip trip = new Trip();
        trip.setId(tripId);

        Transportation transportationToCreate = new Transportation();
        Transportation savedTransportation = new Transportation();
        savedTransportation.setId(200L);
        savedTransportation.setTrip(trip);

        TransportationDto expectedDto = new TransportationDto(
            "200",
            "1",
            TransportationMode.WALK,
            "minimalPolyline",
            1000,
            600,
            "Start Point",
            "End Point",
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null
        );

        when(transportationMapper.transportationCreateDtoToEntity(createDto)).thenReturn(transportationToCreate);
        when(tripService.getTripEntityById(tripId)).thenReturn(trip);
        when(transportationRepository.save(any(Transportation.class))).thenReturn(savedTransportation);
        when(transportationMapper.entityToTransportationDto(savedTransportation)).thenReturn(expectedDto);

        // When
        TransportationDto result = transportationService.createTransportation(tripId, createDto);

        // Then
        assertNotNull(result);
        assertEquals("200", result.id());
        assertEquals(TransportationMode.WALK, result.transportationMode());
        assertEquals("minimalPolyline", result.encodedPolyline());
    }

    @Test
    public void createTransportation_withTRANSIT_success() {
        // Given
        Long tripId = 1L;
        TransportationCreateDto createDto = new TransportationCreateDto(
            TransportationMode.TRANSIT,
            "publicTransportPolyline",
            25000,
            3600,
            "Central Station",
            "Airport Terminal",
            new BigDecimal("12.80"),
            null,
            null,
            LocalDateTime.of(2025, 6, 10, 14, 15),
            LocalDateTime.of(2025, 6, 10, 15, 15),
            null,
            null,
            null
        );

        Trip trip = new Trip();
        trip.setId(tripId);

        Transportation transportationToCreate = new Transportation();
        Transportation savedTransportation = new Transportation();
        savedTransportation.setId(300L);
        savedTransportation.setTrip(trip);

        TransportationDto expectedDto = new TransportationDto(
            "300",
            "1",
            TransportationMode.TRANSIT,
            "publicTransportPolyline",
            25000,
            3600,
            "Central Station",
            "Airport Terminal",
            new BigDecimal("12.80"),
            null,
            null,
            LocalDateTime.of(2025, 6, 10, 14, 15),
            LocalDateTime.of(2025, 6, 10, 15, 15),
            null,
            null,
            null
        );

        when(transportationMapper.transportationCreateDtoToEntity(createDto)).thenReturn(transportationToCreate);
        when(tripService.getTripEntityById(tripId)).thenReturn(trip);
        when(transportationRepository.save(any(Transportation.class))).thenReturn(savedTransportation);
        when(transportationMapper.entityToTransportationDto(savedTransportation)).thenReturn(expectedDto);

        // When
        TransportationDto result = transportationService.createTransportation(tripId, createDto);

        // Then
        assertNotNull(result);
        assertEquals("300", result.id());
        assertEquals(TransportationMode.TRANSIT, result.transportationMode());
        assertEquals(new BigDecimal("12.80"), result.estimatedCost());
    }
}