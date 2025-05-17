package at.ac.tuwien.sepr.groupphase.backend.unittests;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.LocationCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.LocationDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TripDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Location;
import at.ac.tuwien.sepr.groupphase.backend.entity.LocationType;
import at.ac.tuwien.sepr.groupphase.backend.entity.Trip;
import at.ac.tuwien.sepr.groupphase.backend.mapper.LocationMapper;
import at.ac.tuwien.sepr.groupphase.backend.mapper.TripMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.LocationRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.LocationServiceImpl;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.TripServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
public class LocationServiceTest {

    @Mock
    private LocationRepository locationRepository;

    @InjectMocks
    private LocationServiceImpl locationService;

    @Mock
    private LocationMapper locationMapper;

    @Mock
    private TripMapper tripMapper;

    @Mock
    private TripServiceImpl tripService;

    @Test
    public void createLocationPlace_success() {
        long sampleTripId = -1L;
        double sampleLatitude = 1.337;
        double sampleLongitude = 420.69;
        String sampleCountry = "Austria";
        String sampleCity = "Vienna";
        String samplePostalCode = "1060";
        String sampleAddress = "14th Test Street, 1060, Vienna, Austria";
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(5);
        LocationType sampleType = LocationType.PLACE;

        Trip sampleTrip = new Trip("trip1", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 7));
        sampleTrip.setId(sampleTripId);

        LocationCreateDto locationCreateDto =
            new LocationCreateDto(sampleTripId, sampleLatitude, sampleLongitude, sampleCountry, sampleCity, samplePostalCode, sampleAddress, startDate, endDate,
                sampleType);

        LocationDto locationDto =
            new LocationDto(1L, sampleTripId, sampleLatitude, sampleLongitude, sampleCountry, sampleCity, samplePostalCode, sampleAddress, startDate, endDate,
                sampleType);

        TripDetailDto tripDetailDto = new TripDetailDto(sampleTripId, "trip1", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 7), "");

        Location savedLocation = new Location();
        savedLocation.setId(1L);
        savedLocation.setTrip(sampleTrip);
        savedLocation.setLatitude(sampleLatitude);
        savedLocation.setLongitude(sampleLongitude);
        savedLocation.setCountry(sampleCountry);
        savedLocation.setCity(sampleCity);
        savedLocation.setPostalCode(samplePostalCode);
        savedLocation.setType(sampleType);

        Mockito.when(locationMapper.locationCreateDtoToEntity(locationCreateDto)).thenReturn(savedLocation);

        Mockito.when(tripService.getTripById(sampleTripId)).thenReturn(tripDetailDto);
        Mockito.when(tripMapper.tripDetailDtoToEntity(tripDetailDto)).thenReturn(sampleTrip);

        Location cityLocation = new Location();
        cityLocation.setId(2L);
        cityLocation.setTrip(sampleTrip);
        cityLocation.setLatitude(sampleLatitude);
        cityLocation.setLongitude(sampleLongitude);
        cityLocation.setCountry(sampleCountry);
        cityLocation.setCity(sampleCity);
        cityLocation.setPostalCode(samplePostalCode);
        cityLocation.setType(LocationType.CITY);
        Mockito.when(locationMapper.locationToCityLocation(any(Location.class))).thenReturn(cityLocation);

        Location countryLocation = new Location();
        countryLocation.setId(3L);
        countryLocation.setTrip(sampleTrip);
        countryLocation.setLatitude(sampleLatitude);
        countryLocation.setLongitude(sampleLongitude);
        countryLocation.setCountry(sampleCountry);
        countryLocation.setType(LocationType.COUNTRY);
        Mockito.when(locationMapper.locationToCountryLocation(any(Location.class))).thenReturn(countryLocation);

        Mockito.when(locationMapper.entityToLocationDto(any(Location.class))).thenReturn(locationDto);
        Mockito.when(locationRepository.save(any(Location.class))).thenReturn(savedLocation);
        LocationDto result = locationService.createLocation(locationCreateDto);

        assertNotNull(result);
        assertEquals(sampleTripId, result.tripId());
        assertEquals(sampleLatitude, result.latitude());
        assertEquals(sampleLongitude, result.longitude());
        assertEquals(sampleCountry, result.country());
        assertEquals(sampleCity, result.city());
        assertEquals(samplePostalCode, result.postalCode());
        assertEquals(sampleAddress, result.formattedAddress());
        assertEquals(sampleType, result.type());
    }

    @Test
    public void createLocationCity_success() {
        long sampleTripId = -1L;
        double sampleLatitude = 1.337;
        double sampleLongitude = 420.69;
        String sampleCountry = "Austria";
        String sampleCity = "Vienna";
        String samplePostalCode = "1000";
        String sampleAddress = null;
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(5);
        LocationType sampleType = LocationType.CITY;

        Trip sampleTrip = new Trip("trip1", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 7));
        sampleTrip.setId(sampleTripId);

        LocationCreateDto locationCreateDto =
            new LocationCreateDto(sampleTripId, sampleLatitude, sampleLongitude, sampleCountry, sampleCity, samplePostalCode, sampleAddress, startDate, endDate,
                sampleType);

        LocationDto locationDto =
            new LocationDto(1L, sampleTripId, sampleLatitude, sampleLongitude, sampleCountry, sampleCity, samplePostalCode, sampleAddress, startDate, endDate,
                sampleType);

        TripDetailDto tripDetailDto = new TripDetailDto(sampleTripId, "trip1", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 7), "");

        Location savedLocation = new Location();
        savedLocation.setId(1L);
        savedLocation.setTrip(sampleTrip);
        savedLocation.setLatitude(sampleLatitude);
        savedLocation.setLongitude(sampleLongitude);
        savedLocation.setCountry(sampleCountry);
        savedLocation.setCity(sampleCity);
        savedLocation.setPostalCode(samplePostalCode);
        savedLocation.setType(sampleType);

        Mockito.when(locationMapper.locationCreateDtoToEntity(locationCreateDto)).thenReturn(savedLocation);

        Mockito.when(tripService.getTripById(sampleTripId)).thenReturn(tripDetailDto);
        Mockito.when(tripMapper.tripDetailDtoToEntity(tripDetailDto)).thenReturn(sampleTrip);

        Location countryLocation = new Location();
        countryLocation.setId(3L);
        countryLocation.setTrip(sampleTrip);
        countryLocation.setLatitude(sampleLatitude);
        countryLocation.setLongitude(sampleLongitude);
        countryLocation.setCountry(sampleCountry);
        countryLocation.setType(LocationType.COUNTRY);
        Mockito.when(locationMapper.locationToCountryLocation(any(Location.class))).thenReturn(countryLocation);

        Mockito.when(locationMapper.entityToLocationDto(any(Location.class))).thenReturn(locationDto);
        Mockito.when(locationRepository.save(any(Location.class))).thenReturn(savedLocation);
        LocationDto result = locationService.createLocation(locationCreateDto);

        assertNotNull(result);
        assertEquals(sampleTripId, result.tripId());
        assertEquals(sampleLatitude, result.latitude());
        assertEquals(sampleLongitude, result.longitude());
        assertEquals(sampleCountry, result.country());
        assertEquals(sampleCity, result.city());
        assertEquals(samplePostalCode, result.postalCode());
        assertEquals(sampleType, result.type());
    }

    @Test
    public void createLocationCountry_success() {
        long sampleTripId = -1L;
        double sampleLatitude = 1.337;
        double sampleLongitude = 420.69;
        String sampleCountry = "Austria";
        String sampleCity = null;
        String samplePostalCode = null;
        String sampleAddress = null;
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(5);
        LocationType sampleType = LocationType.COUNTRY;

        Trip sampleTrip = new Trip("trip1", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 7));
        sampleTrip.setId(sampleTripId);

        LocationCreateDto locationCreateDto =
            new LocationCreateDto(sampleTripId, sampleLatitude, sampleLongitude, sampleCountry, sampleCity, samplePostalCode, sampleAddress, startDate, endDate,
                sampleType);

        LocationDto locationDto =
            new LocationDto(1L, sampleTripId, sampleLatitude, sampleLongitude, sampleCountry, sampleCity, samplePostalCode, sampleAddress, startDate, endDate,
                sampleType);

        TripDetailDto tripDetailDto = new TripDetailDto(sampleTripId, "trip1", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 7), "");

        Location savedLocation = new Location();
        savedLocation.setId(1L);
        savedLocation.setTrip(sampleTrip);
        savedLocation.setLatitude(sampleLatitude);
        savedLocation.setLongitude(sampleLongitude);
        savedLocation.setCountry(sampleCountry);
        savedLocation.setCity(sampleCity);
        savedLocation.setPostalCode(samplePostalCode);
        savedLocation.setType(sampleType);

        Mockito.when(locationMapper.locationCreateDtoToEntity(locationCreateDto)).thenReturn(savedLocation);

        Mockito.when(tripService.getTripById(sampleTripId)).thenReturn(tripDetailDto);
        Mockito.when(tripMapper.tripDetailDtoToEntity(tripDetailDto)).thenReturn(sampleTrip);

        Mockito.when(locationMapper.entityToLocationDto(any(Location.class))).thenReturn(locationDto);
        Mockito.when(locationRepository.save(any(Location.class))).thenReturn(savedLocation);
        LocationDto result = locationService.createLocation(locationCreateDto);

        assertNotNull(result);
        assertEquals(sampleTripId, result.tripId());
        assertEquals(sampleLatitude, result.latitude());
        assertEquals(sampleLongitude, result.longitude());
        assertEquals(sampleCountry, result.country());
        assertEquals(sampleType, result.type());
    }

    @Test
    public void createLocationPlace_noCountry_throwsException() {
        long sampleTripId = -1L;
        double sampleLatitude = 1.337;
        double sampleLongitude = 420.69;
        String sampleCountry = null;
        String sampleCity = "Vienna";
        String samplePostalCode = "1060";
        String sampleAddress = "14th Test Street, 1060, Vienna, Austria";
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(5);
        LocationType sampleType = LocationType.PLACE;

        LocationCreateDto locationCreateDto =
            new LocationCreateDto(sampleTripId, sampleLatitude, sampleLongitude, sampleCountry, sampleCity, samplePostalCode, sampleAddress, startDate, endDate,
                sampleType);

        assertThrows(NullPointerException.class, () -> locationService.createLocation(locationCreateDto));
    }

    @Test
    public void createLocationPlace_duplicateLocation_throwsException() {
        long sampleTripId = -1L;
        double sampleLatitude = 1;
        double sampleLongitude = 1;
        String sampleCountry = "test";
        String sampleCity = "test";
        String samplePostalCode = "1";
        String sampleAddress = "test";
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(5);
        LocationType sampleType = LocationType.PLACE;

        LocationCreateDto locationCreateDto =
            new LocationCreateDto(sampleTripId, sampleLatitude, sampleLongitude, sampleCountry, sampleCity, samplePostalCode, sampleAddress, startDate, endDate,
                sampleType);

        Location locationEntity = new Location();
        locationEntity.setCity(sampleCity);
        locationEntity.setCountry(sampleCountry);
        locationEntity.setType(sampleType);

        Trip dummyTrip = new Trip();

        Mockito.when(locationMapper.locationCreateDtoToEntity(locationCreateDto)).thenReturn(locationEntity);
        Mockito.when(tripService.getTripById(-1L)).thenReturn(null);
        Mockito.when(tripMapper.tripDetailDtoToEntity(null)).thenReturn(dummyTrip);
        Mockito.when(locationRepository.findByCountryAndCityAndType(sampleCountry, sampleCity, sampleType))
            .thenReturn(Optional.of(locationEntity));

        assertThrows(DataIntegrityViolationException.class, () -> locationService.createLocation(locationCreateDto));
    }
}
