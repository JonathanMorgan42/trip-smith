package at.ac.tuwien.sepr.groupphase.backend.unittests;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.location.LocationCityDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.location.LocationCountryDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.location.LocationCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.location.LocationDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.location.LocationPlaceDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.location.LocationUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.trip.TripDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Location;
import at.ac.tuwien.sepr.groupphase.backend.entity.LocationType;
import at.ac.tuwien.sepr.groupphase.backend.entity.Trip;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.mapper.LocationMapper;
import at.ac.tuwien.sepr.groupphase.backend.mapper.TripMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.LocationRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.TripNotificationsService;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.LocationServiceImpl;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.TripNotification;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.TripNotificationTarget;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.TripNotificationType;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.TripServiceImpl;
import at.ac.tuwien.sepr.groupphase.backend.utils.LocationBuilders;
import at.ac.tuwien.sepr.groupphase.backend.utils.TripBuilders;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static at.ac.tuwien.sepr.groupphase.backend.utils.UserBuilder.defaultUserInfoDtoBuilder;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class LocationServiceTest {

    @Mock
    private LocationRepository locationRepository;

    @Mock
    private LocationMapper locationMapper;

    @Mock
    private TripMapper tripMapper;

    @Mock
    private TripServiceImpl tripService;

    @Mock
    private TripNotificationsService notificationsService;

    @InjectMocks
    private LocationServiceImpl locationService;

    @Test
    public void createLocationPlace_success() {
        long sampleTripId = -1L;
        double sampleLatitude = 1.337;
        double sampleLongitude = 420.69;
        String sampleCountry = "Austria";
        String sampleCity = "Vienna";
        String samplePostalCode = "1060";
        String sampleAddress = "14th Test Street, 1060, Vienna, Austria";
        String sampleName = "test";
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(5);
        LocationType sampleType = LocationType.PLACE;

        Trip sampleTrip = new Trip("trip1", startDate, endDate);
        sampleTrip.setId(sampleTripId);

        LocationCreateDto locationCreateDto =
            new LocationCreateDto(sampleLatitude, sampleLongitude, sampleCountry, sampleCity, samplePostalCode, sampleAddress, sampleName, startDate, endDate,
                sampleType);

        LocationDto locationDto =
            new LocationDto(1L, sampleTripId, sampleLatitude, sampleLongitude, sampleCountry, sampleCity, samplePostalCode, sampleAddress, sampleName,
                startDate, endDate, sampleType);

        Location savedLocation = new Location();
        savedLocation.setId(1L);
        savedLocation.setTrip(sampleTrip);
        savedLocation.setLatitude(sampleLatitude);
        savedLocation.setLongitude(sampleLongitude);
        savedLocation.setCountry(sampleCountry);
        savedLocation.setCity(sampleCity);
        savedLocation.setPostalCode(samplePostalCode);
        savedLocation.setType(sampleType);
        savedLocation.setStartDate(startDate);
        savedLocation.setEndDate(endDate);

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
        cityLocation.setType(LocationType.CITY);
        cityLocation.setChildren(new ArrayList<>());
        Mockito.when(locationMapper.locationToCityLocation(any(Location.class))).thenReturn(cityLocation);

        Location countryLocation = new Location();
        countryLocation.setId(3L);
        countryLocation.setTrip(sampleTrip);
        countryLocation.setLatitude(sampleLatitude);
        countryLocation.setLongitude(sampleLongitude);
        countryLocation.setCountry(sampleCountry);
        countryLocation.setType(LocationType.COUNTRY);
        countryLocation.setChildren(new ArrayList<>());
        Mockito.when(locationMapper.locationToCountryLocation(any(Location.class))).thenReturn(countryLocation);

        Mockito.when(locationMapper.entityToLocationDto(any(Location.class))).thenReturn(locationDto);
        LocationDto result = locationService.createLocation(sampleTripId, locationCreateDto);

        assertAll("Location result field checks",
            () -> assertNotNull(result),
            () -> assertEquals(sampleTripId, result.tripId()),
            () -> assertEquals(sampleLatitude, result.latitude()),
            () -> assertEquals(sampleLongitude, result.longitude()),
            () -> assertEquals(sampleCountry, result.country()),
            () -> assertEquals(sampleCity, result.city()),
            () -> assertEquals(samplePostalCode, result.postalCode()),
            () -> assertEquals(sampleAddress, result.formattedAddress()),
            () -> assertEquals(sampleType, result.type())
        );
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
        String sampleName = "test";
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(5);
        LocationType sampleType = LocationType.CITY;

        Trip sampleTrip = new Trip("trip1", startDate, endDate);
        sampleTrip.setId(sampleTripId);

        LocationCreateDto locationCreateDto =
            new LocationCreateDto(sampleLatitude, sampleLongitude, sampleCountry, sampleCity, samplePostalCode, sampleAddress, sampleName, startDate, endDate,
                sampleType);

        LocationDto locationDto =
            new LocationDto(1L, sampleTripId, sampleLatitude, sampleLongitude, sampleCountry, sampleCity, samplePostalCode, sampleAddress, sampleName,
                startDate, endDate, sampleType);

        Location savedLocation = new Location();
        savedLocation.setId(1L);
        savedLocation.setTrip(sampleTrip);
        savedLocation.setLatitude(sampleLatitude);
        savedLocation.setLongitude(sampleLongitude);
        savedLocation.setCountry(sampleCountry);
        savedLocation.setCity(sampleCity);
        savedLocation.setPostalCode(samplePostalCode);
        savedLocation.setType(sampleType);
        savedLocation.setStartDate(startDate);
        savedLocation.setEndDate(endDate);

        Mockito.when(locationMapper.locationCreateDtoToEntity(locationCreateDto)).thenReturn(savedLocation);

        Mockito.when(tripService.getTripEntityById(sampleTripId)).thenReturn(sampleTrip);

        Location countryLocation = new Location();
        countryLocation.setId(3L);
        countryLocation.setTrip(sampleTrip);
        countryLocation.setLatitude(sampleLatitude);
        countryLocation.setLongitude(sampleLongitude);
        countryLocation.setCountry(sampleCountry);
        countryLocation.setType(LocationType.COUNTRY);
        countryLocation.setChildren(new ArrayList<>());
        Mockito.when(locationMapper.locationToCountryLocation(any(Location.class))).thenReturn(countryLocation);

        Mockito.when(locationMapper.entityToLocationDto(any(Location.class))).thenReturn(locationDto);
        LocationDto result = locationService.createLocation(sampleTripId, locationCreateDto);

        assertAll("Location result basic field checks",
            () -> assertNotNull(result),
            () -> assertEquals(sampleTripId, result.tripId()),
            () -> assertEquals(sampleLatitude, result.latitude()),
            () -> assertEquals(sampleLongitude, result.longitude()),
            () -> assertEquals(sampleCountry, result.country()),
            () -> assertEquals(sampleCity, result.city()),
            () -> assertEquals(samplePostalCode, result.postalCode()),
            () -> assertEquals(sampleType, result.type())
        );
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
        String sampleName = "test";
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(5);
        LocationType sampleType = LocationType.COUNTRY;

        Trip sampleTrip = new Trip("trip1", startDate, endDate);
        sampleTrip.setId(sampleTripId);

        LocationCreateDto locationCreateDto =
            new LocationCreateDto(sampleLatitude, sampleLongitude, sampleCountry, sampleCity, samplePostalCode, sampleAddress, sampleName, startDate, endDate,
                sampleType);

        LocationDto locationDto =
            new LocationDto(1L, sampleTripId, sampleLatitude, sampleLongitude, sampleCountry, sampleCity, samplePostalCode, sampleAddress, sampleName,
                startDate, endDate, sampleType);

        Location savedLocation = new Location();
        savedLocation.setId(1L);
        savedLocation.setTrip(sampleTrip);
        savedLocation.setLatitude(sampleLatitude);
        savedLocation.setLongitude(sampleLongitude);
        savedLocation.setCountry(sampleCountry);
        savedLocation.setCity(sampleCity);
        savedLocation.setPostalCode(samplePostalCode);
        savedLocation.setType(sampleType);
        savedLocation.setStartDate(startDate);
        savedLocation.setEndDate(endDate);

        Mockito.when(locationMapper.locationCreateDtoToEntity(locationCreateDto)).thenReturn(savedLocation);

        Mockito.when(tripService.getTripEntityById(sampleTripId)).thenReturn(sampleTrip);

        Mockito.when(locationMapper.entityToLocationDto(any(Location.class))).thenReturn(locationDto);
        LocationDto result = locationService.createLocation(sampleTripId, locationCreateDto);

        assertAll("Location result checks",
            () -> assertNotNull(result),
            () -> assertEquals(sampleTripId, result.tripId()),
            () -> assertEquals(sampleLatitude, result.latitude()),
            () -> assertEquals(sampleLongitude, result.longitude()),
            () -> assertEquals(sampleCountry, result.country()),
            () -> assertEquals(sampleType, result.type())
        );
    }

    @Test
    public void createLocationOrphan_success() {
        long sampleTripId = -1L;
        double sampleLatitude = 1.337;
        double sampleLongitude = 420.69;
        String sampleCountry = null;
        String sampleCity = null;
        String samplePostalCode = null;
        String sampleAddress = null;
        String sampleName = "test";
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(5);
        LocationType sampleType = LocationType.COUNTRY;

        Trip sampleTrip = new Trip("trip1", startDate, endDate);
        sampleTrip.setId(sampleTripId);

        LocationCreateDto locationCreateDto =
            new LocationCreateDto(sampleLatitude, sampleLongitude, sampleCountry, sampleCity, samplePostalCode, sampleAddress, sampleName, startDate, endDate,
                sampleType);

        LocationDto locationDto =
            new LocationDto(1L, sampleTripId, sampleLatitude, sampleLongitude, sampleCountry, sampleCity, samplePostalCode, sampleAddress, sampleName,
                startDate, endDate, sampleType);

        Location savedLocation = new Location();
        savedLocation.setId(1L);
        savedLocation.setTrip(sampleTrip);
        savedLocation.setLatitude(sampleLatitude);
        savedLocation.setLongitude(sampleLongitude);
        savedLocation.setCountry(sampleCountry);
        savedLocation.setCity(sampleCity);
        savedLocation.setPostalCode(samplePostalCode);
        savedLocation.setType(sampleType);
        savedLocation.setStartDate(startDate);
        savedLocation.setEndDate(endDate);

        Mockito.when(locationMapper.locationCreateDtoToEntity(locationCreateDto)).thenReturn(savedLocation);

        Mockito.when(tripService.getTripEntityById(sampleTripId)).thenReturn(sampleTrip);

        Mockito.when(locationMapper.entityToLocationDto(any(Location.class))).thenReturn(locationDto);
        LocationDto result = locationService.createLocation(sampleTripId, locationCreateDto);

        assertAll("Location result check",
            () -> assertNotNull(result),
            () -> assertEquals(sampleTripId, result.tripId()),
            () -> assertEquals(sampleLatitude, result.latitude()),
            () -> assertEquals(sampleLongitude, result.longitude()),
            () -> assertNull(result.country()),
            () -> assertEquals(sampleType, result.type())
        );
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
        String sampleName = "test";
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(5);
        LocationType sampleType = LocationType.PLACE;

        LocationCreateDto locationCreateDto =
            new LocationCreateDto(sampleLatitude, sampleLongitude, sampleCountry, sampleCity, samplePostalCode, sampleAddress, sampleName, startDate, endDate,
                sampleType);

        assertThrows(NullPointerException.class, () -> locationService.createLocation(sampleTripId, locationCreateDto));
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
        String sampleName = "test";
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(5);

        LocationPlaceDto locationPlaceDto =
            new LocationPlaceDto(3L, tripId, latitude, longitude, country, city, postalCode, address, sampleName, startDate, endDate, LocationType.PLACE);

        LocationCityDto locationCityDto =
            new LocationCityDto(2L, tripId, latitude, longitude, country, city, postalCode, address, sampleName, startDate, endDate, LocationType.CITY,
                List.of(locationPlaceDto));

        LocationCountryDto locationCountryDto =
            new LocationCountryDto(1L, tripId, latitude, longitude, country, startDate, endDate, LocationType.COUNTRY, List.of(locationCityDto));

        Location dummylocation = new Location();

        TripDetailDto trip = new TripDetailDto(tripId, "", LocalDate.of(2222, 2, 2), LocalDate.of(2223, 3, 3), defaultUserInfoDtoBuilder().build(), true);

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

    @Test
    public void deleteLocations_throwsNotFoundException() {
        Mockito.when(locationRepository.findById(any(Long.class))).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> locationService.deleteLocation(0L));
    }

    @Test
    public void updateLocationsPlace_success() {
        long id = -1L;
        double sampleLatitude = 1;
        double sampleLongitude = 1;
        String sampleCountry = "test";
        String sampleCity = "test";
        String samplePostalCode = "1";
        String sampleAddress = "test";
        String sampleName = "updated";
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(5);
        LocationType sampleType = LocationType.PLACE;

        Trip dummyTrip = new Trip();
        dummyTrip.setStartDate(startDate.minusDays(1));
        dummyTrip.setEndDate(endDate.plusDays(1));
        dummyTrip.setId(-1L);

        Location locationEntity = new Location();
        locationEntity.setId(id);
        locationEntity.setLongitude(sampleLongitude);
        locationEntity.setLatitude(sampleLatitude);
        locationEntity.setCity(sampleCity);
        locationEntity.setCountry(sampleCountry);
        locationEntity.setFormattedAddress(sampleAddress);
        locationEntity.setPostalCode(samplePostalCode);
        locationEntity.setLocationName(sampleName);
        locationEntity.setType(sampleType);
        locationEntity.setTrip(dummyTrip);
        locationEntity.setStartDate(startDate);
        locationEntity.setEndDate(endDate);
        locationEntity.setParent(null);
        locationEntity.setChildren(List.of());

        LocationUpdateDto locationUpdateDto =
            new LocationUpdateDto(sampleName, startDate, endDate, sampleLatitude, sampleLongitude, sampleCountry, sampleCity, samplePostalCode, sampleAddress,
                sampleType);

        LocationDto locationDto =
            new LocationDto(id, -1L, sampleLatitude, sampleLongitude, sampleCountry, sampleCity, samplePostalCode, sampleAddress, sampleName, startDate,
                endDate, LocationType.PLACE);

        Mockito.when(locationRepository.findById(id)).thenReturn(Optional.of(locationEntity));
        Mockito.when(locationRepository.save(locationEntity)).thenReturn(locationEntity);
        Mockito.when(locationMapper.entityToLocationDto(any(Location.class))).thenReturn(locationDto);

        Mockito.doNothing().when(tripService).checkGeneralAccess(-1L);

        LocationDto result = locationService.updateLocation(id, locationUpdateDto);

        assertNotNull(result);
        assertEquals(result, locationDto);
    }

    @Test
    public void updateLocation_throwsNotFoundException() {
        double sampleLatitude = 1;
        double sampleLongitude = 1;
        String sampleCountry = "test";
        String sampleCity = "test";
        String samplePostalCode = "1";
        String sampleAddress = "test";
        String sampleName = "updated";
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(5);
        LocationType sampleType = LocationType.PLACE;

        LocationUpdateDto locationUpdateDto =
            new LocationUpdateDto(sampleName, startDate, endDate, sampleLatitude, sampleLongitude, sampleCountry, sampleCity, samplePostalCode, sampleAddress,
                sampleType);

        Mockito.when(locationRepository.findById(any(Long.class))).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> locationService.updateLocation(0L, locationUpdateDto));
    }

    @Test
    void createLocation_shouldCallSendNotification() {
        Long tripId = 42L;
        LocationCreateDto locationCreateDto = LocationBuilders.defaultLocationCreateDto().build();
        Location savedLocation = LocationBuilders.defaultLocation().build();
        LocationDto locationDto = LocationBuilders.defaultLocationDto().build();
        Trip trip = TripBuilders.defaultTrip().build();

        Mockito.when(locationMapper.locationCreateDtoToEntity(locationCreateDto)).thenReturn(savedLocation);

        Mockito.when(tripService.getTripEntityById(tripId)).thenReturn(trip);

        Mockito.when(locationMapper.entityToLocationDto(any(Location.class))).thenReturn(locationDto);
        // Act
        locationService.createLocation(tripId, locationCreateDto);

        // Assert
        verify(notificationsService, times(1))
            .sendNotification(eq(tripId), any(TripNotification.class));

        ArgumentCaptor<TripNotification> captor = ArgumentCaptor.forClass(TripNotification.class);
        verify(notificationsService).sendNotification(eq(tripId), captor.capture());

        TripNotification notification = captor.getValue();
        assertEquals(TripNotificationType.CREATE, notification.type());
        assertEquals(TripNotificationTarget.LOCATION, notification.target());
    }

    @Test
    void updateLocation_shouldCallSendNotification() {
        Long locationId = 42L;
        LocationUpdateDto locationUpdateDto = LocationBuilders.defaultLocationUpdateDto().build();
        Location savedLocation = LocationBuilders.defaultLocation().build();
        LocationDto locationDto = LocationBuilders.defaultLocationDto().build();
        Trip trip = TripBuilders.defaultTrip().build();

        Mockito.when(locationMapper.entityToLocationDto(any(Location.class))).thenReturn(locationDto);
        Mockito.when(locationRepository.findById(locationId)).thenReturn(Optional.of(savedLocation));
        Mockito.when(locationRepository.save(savedLocation)).thenReturn(savedLocation);
        // Act
        locationService.updateLocation(locationId, locationUpdateDto);

        // Assert
        verify(notificationsService, times(1))
            .sendNotification(eq(trip.getId()), any(TripNotification.class));

        ArgumentCaptor<TripNotification> captor = ArgumentCaptor.forClass(TripNotification.class);
        verify(notificationsService).sendNotification(eq(trip.getId()), captor.capture());

        TripNotification notification = captor.getValue();
        assertEquals(TripNotificationType.UPDATE, notification.type());
        assertEquals(TripNotificationTarget.LOCATION, notification.target());
    }


    @Test
    void deleteLocation_shouldCallSendNotification() {
        Long locationId = 42L;
        Location savedLocation = LocationBuilders.defaultLocation().build();
        Trip trip = TripBuilders.defaultTrip().build();

        Mockito.when(locationRepository.findById(locationId)).thenReturn(Optional.of(savedLocation));
        // Act
        locationService.deleteLocation(locationId);

        // Assert
        verify(notificationsService, times(1))
            .sendNotification(eq(trip.getId()), any(TripNotification.class));

        ArgumentCaptor<TripNotification> captor = ArgumentCaptor.forClass(TripNotification.class);
        verify(notificationsService).sendNotification(eq(trip.getId()), captor.capture());

        TripNotification notification = captor.getValue();
        assertEquals(TripNotificationType.DELETE, notification.type());
        assertEquals(TripNotificationTarget.LOCATION, notification.target());
    }
}
