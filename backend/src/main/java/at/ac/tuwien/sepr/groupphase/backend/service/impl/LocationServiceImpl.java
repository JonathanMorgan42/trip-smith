package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.LocationCountryDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.LocationCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.LocationDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Location;
import at.ac.tuwien.sepr.groupphase.backend.entity.LocationType;
import at.ac.tuwien.sepr.groupphase.backend.entity.Trip;
import at.ac.tuwien.sepr.groupphase.backend.mapper.LocationMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.LocationRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.LocationService;
import at.ac.tuwien.sepr.groupphase.backend.service.TripService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.lang.invoke.MethodHandles;
import java.util.List;
import java.util.Optional;

@Service
@Validated
@RequiredArgsConstructor
public class LocationServiceImpl implements LocationService {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final LocationRepository locationRepository;
    private final LocationMapper locationMapper;
    private final TripService tripService;

    @Override
    public LocationDto createLocation(@Valid LocationCreateDto createDto) throws DataIntegrityViolationException {
        LOGGER.trace("Creating location {}", createDto);
        Location locationToCreate = locationMapper.locationCreateDtoToEntity(createDto);
        Trip trip = tripService.getTripEntityById(createDto.tripId());
        locationToCreate.setTrip(trip);

        // Duplicate protection
        Optional<Location> existingLocation =
            locationRepository.findByCountryAndCityAndType(locationToCreate.getCountry(), locationToCreate.getCity(), locationToCreate.getType());

        if (existingLocation.isPresent()) {
            throw new DataIntegrityViolationException("Duplicate Location: \n" + locationToCreate);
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

        possibleCity.ifPresentOrElse(
            city -> setParentAndChild(city, locationToCreate),
            () -> {
                if (locationToCreate.getCity() != null) {
                    Location cityToCreate = locationMapper.locationToCityLocation(locationToCreate);
                    setParentAndChild(cityToCreate, locationToCreate);
                    setCountry(cityToCreate, trip);
                    createLocationAutomatically(cityToCreate);
                } else {
                    setCountry(locationToCreate, trip);
                }
            }
        );
    }

    private void setCountry(Location locationToCreate, Trip trip) {
        if (locationToCreate.getCountry() == null) {
            return;
        }

        Optional<Location> possibleCountry =
            locationRepository.findByTypeAndCountryAndTripId(LocationType.COUNTRY, locationToCreate.getCountry(), trip.getId());

        possibleCountry.ifPresentOrElse(
            country -> setParentAndChild(country, locationToCreate),
            () -> {
                Location countryToCreate = locationMapper.locationToCountryLocation(locationToCreate);
                setParentAndChild(countryToCreate, locationToCreate);
                createLocationAutomatically(countryToCreate);
            }
        );
    }

    private void setParentAndChild(Location parentLocation, Location childLocation) {
        childLocation.setParent(parentLocation);
        parentLocation.getChildren().add(childLocation);
    }

    // Everytime a location needs to be created automatically by the system we call this function to log that this occurs.
    // We need to create locations automatically either when a location is of type city and has a country
    // or when a location is of type place and has a city and/or country.
    private void createLocationAutomatically(@Valid Location toCreate) {
        LOGGER.trace("Creating location automatically {}", toCreate);
        locationRepository.save(toCreate);
    }

    @Override
    public List<LocationCountryDto> getLocationsByTripId(Long tripId) {
        List<Location> countryLocations = locationRepository.findByTripIdAndType(tripId, LocationType.COUNTRY);

        return countryLocations.stream()
            .map(locationMapper::entityToLocationCountryDto)
            .toList();
    }
}
