package at.ac.tuwien.sepr.groupphase.backend.unittests;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.LocationCityDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.LocationCountryDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.LocationCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.LocationDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.LocationPlaceDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TripDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Location;
import at.ac.tuwien.sepr.groupphase.backend.entity.LocationType;
import at.ac.tuwien.sepr.groupphase.backend.entity.Trip;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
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
import java.util.List;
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
        String sampleLocationName = "Test Place";
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(5);
        LocationType sampleType = LocationType.PLACE;

        Trip sampleTrip = new Trip("trip1", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 7));
        sampleTrip.setId(sampleTripId);

        LocationCreateDto locationCreateDto =
            new LocationCreateDto(sampleTripId, sampleLatitude, sampleLongitude, sampleCountry, sampleCity, samplePostalCode, sampleAddress, sampleLocationName, startDate, endDate,
                sampleType);

        LocationDto locationDto =
            new LocationDto(1L, sampleTripId, sampleLatitude, sampleLongitude, sampleCountry, sampleCity, samplePostalCode, sampleAddress, sampleLocationName, startDate, endDate,
                sampleType);

        Location savedLocation = new Location();
        savedLocation.setId(1L);
        savedLocation.setTrip(sampleTrip);
        savedLocation.setLatitude(sampleLatitude);
        savedLocation.setLongitude(sampleLongitude);
        savedLocation.setCountry(sampleCountry);
        savedLocation.setCity(sampleCity);
        savedLocation.setPostalCode(samplePostalCode);
        savedLocation.setLocationName(sampleLocationName);
        savedLocation.setType(sampleType);

        Mockito.when(locationMapper.locationCreateDtoToEntity(locationCreateDto)).thenReturn(savedLocation);

        Mockito.when(tripService.getTripEntityById(sampleTripId)).thenReturn(sampleTrip);

        Location cityLocation = new Location();
        cityLocation.setId(2L);
        cityLocation.setTrip(sampleTrip);
        cityLocation.setLatitude(sampleLatitude);
        cityLocation.setLongitude(sampleLongitude);
        cityLocation.setCountry(sampleCountry);
        cityLocation.setCity(sampleCity);
        cityLocation.setPostalCode(samplePostalCode);
        cityLocation.setLocationName(sampleLocationName);
        cityLocation.setType(LocationType.CITY);
        Mockito.when(locationMapper.locationToCityLocation(any(Location.class))).thenReturn(cityLocation);

        Location countryLocation = new Location();
        countryLocation.setId(3L);
        countryLocation.setTrip(sampleTrip);
        countryLocation.setLatitude(sampleLatitude);
        countryLocation.setLongitude(sampleLongitude);
        countryLocation.setCountry(sampleCountry);
        countryLocation.setLocationName(sampleLocationName);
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
        assertEquals(sampleLocationName, result.locationName());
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
        String sampleLocationName = "Vienna City";
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(5);
        LocationType sampleType = LocationType.CITY;

        Trip sampleTrip = new Trip("trip1", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 7));
        sampleTrip.setId(sampleTripId);

        LocationCreateDto locationCreateDto =
            new LocationCreateDto(sampleTripId, sampleLatitude, sampleLongitude, sampleCountry, sampleCity, samplePostalCode, sampleAddress, sampleLocationName, startDate, endDate,
                sampleType);

        LocationDto locationDto =
            new LocationDto(1L, sampleTripId, sampleLatitude, sampleLongitude, sampleCountry, sampleCity, samplePostalCode, sampleAddress, sampleLocationName, startDate, endDate,
                sampleType);

        Location savedLocation = new Location();
        savedLocation.setId(1L);
        savedLocation.setTrip(sampleTrip);
        savedLocation.setLatitude(sampleLatitude);
        savedLocation.setLongitude(sampleLongitude);
        savedLocation.setCountry(sampleCountry);
        savedLocation.setCity(sampleCity);
        savedLocation.setPostalCode(samplePostalCode);
        savedLocation.setLocationName(sampleLocationName);
        savedLocation.setType(sampleType);

        Mockito.when(locationMapper.locationCreateDtoToEntity(locationCreateDto)).thenReturn(savedLocation);

        Mockito.when(tripService.getTripEntityById(sampleTripId)).thenReturn(sampleTrip);

        Location countryLocation = new Location();
        countryLocation.setId(3L);
        countryLocation.setTrip(sampleTrip);
        countryLocation.setLatitude(sampleLatitude);
        countryLocation.setLongitude(sampleLongitude);
        countryLocation.setCountry(sampleCountry);
        countryLocation.setLocationName(sampleLocationName);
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
        assertEquals(sampleLocationName, result.locationName());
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
        String sampleLocationName = null;
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(5);
        LocationType sampleType = LocationType.COUNTRY;

        Trip sampleTrip = new Trip("trip1", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 7));
        sampleTrip.setId(sampleTripId);

        LocationCreateDto locationCreateDto =
            new LocationCreateDto(sampleTripId, sampleLatitude, sampleLongitude, sampleCountry, sampleCity, samplePostalCode, sampleAddress, sampleLocationName, startDate, endDate,
                sampleType);

        LocationDto locationDto =
            new LocationDto(1L, sampleTripId, sampleLatitude, sampleLongitude, sampleCountry, sampleCity, samplePostalCode, sampleAddress, sampleLocationName, startDate, endDate,
                sampleType);

        Location savedLocation = new Location();
        savedLocation.setId(1L);
        savedLocation.setTrip(sampleTrip);
        savedLocation.setLatitude(sampleLatitude);
        savedLocation.setLongitude(sampleLongitude);
        savedLocation.setCountry(sampleCountry);
        savedLocation.setCity(sampleCity);
        savedLocation.setPostalCode(samplePostalCode);
        savedLocation.setLocationName(sampleLocationName);
        savedLocation.setType(sampleType);

        Mockito.when(locationMapper.locationCreateDtoToEntity(locationCreateDto)).thenReturn(savedLocation);

        Mockito.when(tripService.getTripEntityById(sampleTripId)).thenReturn(sampleTrip);

        Mockito.when(locationMapper.entityToLocationDto(any(Location.class))).thenReturn(locationDto);
        Mockito.when(locationRepository.save(any(Location.class))).thenReturn(savedLocation);
        LocationDto result = locationService.createLocation(locationCreateDto);

        assertNotNull(result);
        assertEquals(sampleTripId, result.tripId());
        assertEquals(sampleLatitude, result.latitude());
        assertEquals(sampleLongitude, result.longitude());
        assertEquals(sampleCountry, result.country());
        assertEquals(sampleLocationName, result.locationName());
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
        String sampleLocationName = "Test Location";
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(5);
        LocationType sampleType = LocationType.PLACE;

        LocationCreateDto locationCreateDto =
            new LocationCreateDto(sampleTripId, sampleLatitude, sampleLongitude, sampleCountry, sampleCity, samplePostalCode, sampleAddress, sampleLocationName, startDate, endDate,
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
        String sampleLocationName = "Test Location";
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(5);
        LocationType sampleType = LocationType.PLACE;

        LocationCreateDto locationCreateDto =
            new LocationCreateDto(sampleTripId, sampleLatitude, sampleLongitude, sampleCountry, sampleCity, samplePostalCode, sampleAddress, sampleLocationName, startDate, endDate,
                sampleType);

        Trip dummyTrip = new Trip();
        dummyTrip.setId(sampleTripId);

        Location locationEntity = new Location();
        locationEntity.setCity(sampleCity);
        locationEntity.setCountry(sampleCountry);
        locationEntity.setType(sampleType);
        locationEntity.setTrip(dummyTrip);
        locationEntity.setStartDate(startDate);
        locationEntity.setEndDate(endDate);
        locationEntity.setLocationName(sampleLocationName);

        Mockito.when(locationMapper.locationCreateDtoToEntity(locationCreateDto)).thenReturn(locationEntity);
        Mockito.when(tripService.getTripEntityById(-1L)).thenReturn(dummyTrip);
        Mockito.when(
                locationRepository.findByCountryAndCityAndTypeAndTripIdAndStartDateAndEndDate(sampleCountry, sampleCity, sampleType, sampleTripId, startDate,
                    endDate))
            .thenReturn(Optional.of(locationEntity));

        assertThrows(DataIntegrityViolationException.class, () -> locationService.createLocation(locationCreateDto));
    }

    @Test
    public void getLocationsByTripId_success() {
        long tripId = -1L;
        double latitude = 1;
        double longitude = 1;
        String country = "test";
        String city = "test";
        String postalCode = "1";
        String address = "test";
        String locationName = "Test Location";
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(5);

        LocationPlaceDto locationPlaceDto =
            new LocationPlaceDto(3L, tripId, latitude, longitude, country, city, postalCode, address, locationName, startDate, endDate, LocationType.PLACE);

        LocationCityDto locationCityDto =
            new LocationCityDto(2L, tripId, latitude, longitude, country, city, postalCode, address, startDate, endDate, LocationType.CITY,
                List.of(locationPlaceDto));

        LocationCountryDto locationCountryDto =
            new LocationCountryDto(1L, tripId, latitude, longitude, country, startDate, endDate, LocationType.COUNTRY, List.of(locationCityDto));

        Location dummylocation = new Location();

        TripDetailDto trip = new TripDetailDto(tripId, "", LocalDate.of(2222, 2, 2), LocalDate.of(2223, 3, 3), "");

        Mockito.when(tripService.getTripById(tripId)).thenReturn(trip);

        Mockito.when(locationRepository.findByTripIdAndType(tripId, LocationType.COUNTRY))
            .thenReturn(List.of(dummylocation));

        Mockito.when(locationMapper.entityToLocationCountryDto(any(Location.class))).thenReturn(locationCountryDto);

        List<LocationCountryDto> result = locationService.getLocationsByTripId(tripId);

        assertNotNull(result);
        assertEquals(result, List.of(locationCountryDto));
    }

    @Test
    public void getLocationsByTripId_invalidTripId_throwsException() {
        assertThrows(NotFoundException.class, () -> locationService.getLocationsByTripId(-1L));
    }
}