package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.LocationCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.LocationDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Location;
import at.ac.tuwien.sepr.groupphase.backend.entity.LocationType;
import at.ac.tuwien.sepr.groupphase.backend.entity.Trip;
import at.ac.tuwien.sepr.groupphase.backend.exception.DuplicateException;
import at.ac.tuwien.sepr.groupphase.backend.mapper.LocationMapper;
import at.ac.tuwien.sepr.groupphase.backend.mapper.TripMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.LocationRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.LocationService;
import at.ac.tuwien.sepr.groupphase.backend.service.TripService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.Optional;

@Service
@Validated
@RequiredArgsConstructor
public class LocationServiceImpl implements LocationService {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final LocationRepository locationRepository;
    private final LocationMapper locationMapper;
    private final TripMapper tripMapper;
    private final TripService tripService;

    @Override
    public LocationDto createLocation(@Valid LocationCreateDto createDto) throws DuplicateException {
        LOGGER.trace("Creating location {}", createDto);
        Location locationToCreate = locationMapper.locationCreateDtoToEntity(createDto);
        Trip trip = tripMapper.tripDetailDtoToEntity(tripService.getTripById(createDto.tripId()));
        locationToCreate.setTrip(trip);

        // Duplicate protection
        Optional<Location> existingLocation =
            locationRepository.findByCountryAndCityAndType(locationToCreate.getCountry(), locationToCreate.getCity(), locationToCreate.getType());

        if (existingLocation.isPresent()) {
            throw new DuplicateException("Duplicate Location: \n" + locationToCreate);
        }

        // Location hierarchy logic
        if (locationToCreate.getType() == LocationType.CITY) {
            setCountry(locationToCreate, trip);
        } else if (locationToCreate.getType() == LocationType.PLACE) {
            setCity(locationToCreate, trip);
        } else if (locationToCreate.getType() == LocationType.COUNTRY) {
            locationToCreate.setParent(null);
        }

        Location savedLocation = locationRepository.save(locationToCreate);
        return locationMapper.entityToLocationDto(savedLocation);
    }

    private void setCity(Location locationToCreate, Trip trip) {
        Optional<Location> possibleCity =
            locationRepository.findByTypeAndCityAndTripId(LocationType.CITY, locationToCreate.getCity(), trip.getId());

        if (possibleCity.isPresent()) {
            setParentAndChild(possibleCity.get(), locationToCreate);
        } else if (locationToCreate.getCity() != null) {
            Location cityToCreate = new Location();
            cityToCreate.setTrip(trip);
            cityToCreate.setCountry(locationToCreate.getCountry());
            cityToCreate.setLatitude(locationToCreate.getLatitude());
            cityToCreate.setLongitude(locationToCreate.getLongitude());
            cityToCreate.setCity(locationToCreate.getCity());
            cityToCreate.setPostalCode(locationToCreate.getPostalCode());
            cityToCreate.setType(LocationType.CITY);

            setParentAndChild(cityToCreate, locationToCreate);
            setCountry(cityToCreate, trip);
            createLocationAutomatically(cityToCreate);
        } else {
            setCountry(locationToCreate, trip);
        }
    }

    private void setCountry(Location locationToCreate, Trip trip) {
        if (locationToCreate.getCountry() == null) {
            return;
        }

        Optional<Location> possibleCountry =
            locationRepository.findByTypeAndCountryAndTripId(LocationType.COUNTRY, locationToCreate.getCountry(), trip.getId());

        if (possibleCountry.isPresent()) {
            setParentAndChild(possibleCountry.get(), locationToCreate);
        } else {
            Location countryToCreate = new Location();
            countryToCreate.setTrip(trip);
            countryToCreate.setCountry(locationToCreate.getCountry());
            countryToCreate.setLatitude(locationToCreate.getLatitude());
            countryToCreate.setLongitude(locationToCreate.getLongitude());
            countryToCreate.setType(LocationType.COUNTRY);

            setParentAndChild(countryToCreate, locationToCreate);
            createLocationAutomatically(countryToCreate);
        }
    }

    private void setParentAndChild(Location parentLocation, Location childLocation) {
        childLocation.setParent(parentLocation);

        if (parentLocation.getChildren() == null) {
            parentLocation.setChildren(new ArrayList<>());
        }
        parentLocation.getChildren().add(childLocation);
    }

    private void createLocationAutomatically(@Valid Location toCreate) {
        LOGGER.trace("Creating location automatically {}", toCreate);
        locationRepository.save(toCreate);
    }
}
