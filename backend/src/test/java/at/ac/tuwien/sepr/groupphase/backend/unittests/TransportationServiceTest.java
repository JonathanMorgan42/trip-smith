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
            100L,
            1L,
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
        assertEquals(100L, result.id());
        assertEquals(1L, result.tripId());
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
            200L,
            1L,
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
        assertEquals(200L, result.id());
        assertEquals(TransportationMode.WALK, result.transportationMode());
        assertEquals("minimalPolyline", result.encodedPolyline());
    }

    @Test
    public void createTransportation_withTRANSIT_success() {
        // Given
        Long tripId = 1L;
        TransportationCreateDto createDto = new TransportationCreateDto(
            TransportationMode.TRANSIT,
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
            300L,
            1L,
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
        assertEquals(300L, result.id());
        assertEquals(TransportationMode.TRANSIT, result.transportationMode());
        assertEquals(new BigDecimal("12.80"), result.estimatedCost());
    }

    @Test
    public void getTransportationById_success() {
        Long transportationId = 100L;
        Transportation transportation = new Transportation();
        transportation.setId(transportationId);
        transportation.setTransportationMode(TransportationMode.DRIVE);
        transportation.setStartAddress("Vienna, Austria");
        transportation.setEndAddress("Salzburg, Austria");

        TransportationDto expectedDto = new TransportationDto(
            100L,
            1L,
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

        when(transportationRepository.findById(transportationId)).thenReturn(java.util.Optional.of(transportation));
        when(transportationMapper.entityToTransportationDto(transportation)).thenReturn(expectedDto);

        TransportationDto result = transportationService.getTransportationById(transportationId);

        assertNotNull(result);
        assertEquals(100L, result.id());
        assertEquals(TransportationMode.DRIVE, result.transportationMode());
        assertEquals("Vienna, Austria", result.startAddress());
        assertEquals("Salzburg, Austria", result.endAddress());
    }

    @Test
    public void getTransportationById_notFound_throwsNotFoundException() {
        Long nonExistentId = 999L;
        when(transportationRepository.findById(nonExistentId)).thenReturn(java.util.Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class,
            () -> transportationService.getTransportationById(nonExistentId));
        assertEquals("Transportation not found with id: " + nonExistentId, exception.getMessage());
    }

    @Test
    public void getTransportationsByTripId_success() {
        Long tripId = 1L;
        Trip trip = new Trip();
        trip.setId(tripId);

        Transportation transportation1 = new Transportation();
        transportation1.setId(100L);
        transportation1.setTransportationMode(TransportationMode.DRIVE);

        Transportation transportation2 = new Transportation();
        transportation2.setId(200L);
        transportation2.setTransportationMode(TransportationMode.WALK);

        java.util.List<Transportation> transportations = java.util.List.of(transportation1, transportation2);

        TransportationDto dto1 = new TransportationDto(100L, 1L, TransportationMode.DRIVE, null, null, null,
            "Start1", "End1", null, null, null, null, null, null, null, null);
        TransportationDto dto2 = new TransportationDto(200L, 1L, TransportationMode.WALK, null, null, null,
            "Start2", "End2", null, null, null, null, null, null, null, null);

        when(tripService.getTripEntityById(tripId)).thenReturn(trip);
        when(transportationRepository.findByTripId(tripId)).thenReturn(transportations);
        when(transportationMapper.entityToTransportationDto(transportation1)).thenReturn(dto1);
        when(transportationMapper.entityToTransportationDto(transportation2)).thenReturn(dto2);


        java.util.List<TransportationDto> result = transportationService.getTransportationsByTripId(tripId);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(100L, result.get(0).id());
        assertEquals(TransportationMode.DRIVE, result.get(0).transportationMode());
        assertEquals(200L, result.get(1).id());
        assertEquals(TransportationMode.WALK, result.get(1).transportationMode());
    }
}