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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.stream.Stream;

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

    private TransportationCreateDto createSampleTransportationCreateDto(TransportationMode mode) {
        return new TransportationCreateDto(
            mode, "encodedPolylineData123", 15000, 1800,
            "Vienna, Austria", "Salzburg, Austria", new BigDecimal("45.50"),
            new BigDecimal("1.45"), GasType.GASOLINE,
            LocalDateTime.of(2025, 6, 10, 9, 0),
            LocalDateTime.of(2025, 6, 10, 11, 30),
            false, false, false);
    }

    private TransportationDto createSampleTransportationDto(long id, long tripId, TransportationMode mode) {
        return new TransportationDto(String.valueOf(id), String.valueOf(tripId),
            mode, "encodedPolylineData123", 15000, 1800, "Vienna, Austria", "Salzburg, Austria",
            new BigDecimal("45.50"), new BigDecimal("1.45"), GasType.GASOLINE,
            LocalDateTime.of(2025, 6, 10, 9, 0), LocalDateTime.of(2025, 6, 10, 11, 30),
            false, false, false);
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
        // Arrange
        Long tripId = 1L;
        TransportationCreateDto createDto = createSampleTransportationCreateDto(mode);

        Trip trip = new Trip("Test Trip", LocalDate.of(2025, 6, 10), LocalDate.of(2025, 6, 15));
        trip.setId(tripId);

        Transportation transportationToSave = new Transportation();
        Transportation savedTransportation = new Transportation();
        savedTransportation.setId(100L);
        savedTransportation.setTrip(trip);

        TransportationDto expectedDto = createSampleTransportationDto(100L, tripId, mode);

        when(transportationMapper.transportationCreateDtoToEntity(createDto)).thenReturn(transportationToSave);
        when(tripService.getTripEntityById(tripId)).thenReturn(trip);
        when(transportationRepository.save(any(Transportation.class))).thenReturn(savedTransportation);
        when(transportationMapper.entityToTransportationDto(savedTransportation)).thenReturn(expectedDto);

        // When
        TransportationDto result = transportationService.createTransportation(tripId, createDto);

        // Then
        assertNotNull(result);
        assertEquals(expectedDto, result);
    }

    @Test
    public void createTransportation_withoutTripId_throwsException() {
        // Given
        TransportationCreateDto createDto = createSampleTransportationCreateDto(TransportationMode.DRIVE);

        // When & Then
        assertThrows(Exception.class, () -> transportationService.createTransportation(null, createDto));
    }

    @Test
    public void createTransportation_whenTripNotFound_throwsNotFoundException() {
        // Given
        Long nonExistentTripId = 999L;
        TransportationCreateDto createDto = createSampleTransportationCreateDto(TransportationMode.DRIVE);
        Transportation transportationToCreate = new Transportation();

        when(transportationMapper.transportationCreateDtoToEntity(createDto)).thenReturn(transportationToCreate);
        when(tripService.getTripEntityById(nonExistentTripId)).thenThrow(new NotFoundException("Trip not found"));

        // When & Then
        assertThrows(NotFoundException.class, () -> transportationService.createTransportation(nonExistentTripId, createDto));
    }

    @Test
    public void createTransportation_whenRepositorySaveFails_throwsRuntimeException() {
        // Given
        Long tripId = 1L;
        TransportationCreateDto createDto = createSampleTransportationCreateDto(TransportationMode.DRIVE);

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
}