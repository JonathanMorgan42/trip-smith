package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.LocationCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.LocationDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Location;
import at.ac.tuwien.sepr.groupphase.backend.entity.LocationType;
import at.ac.tuwien.sepr.groupphase.backend.entity.Trip;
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
import java.util.List;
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
    public LocationDto createLocation(@Valid LocationCreateDto createDto) {
        LOGGER.trace("Creating location {}", createDto);
        Location locationToCreate = locationMapper.locationCreateDtoToEntity(createDto);
        Trip trip = tripMapper.tripDetailDtoToEntity(tripService.getTripById(createDto.tripId()));
        locationToCreate.setTrip(trip);

        // TODO: Add Duplicate Validation

        // Location hierarchy logic
        if (locationToCreate.getType() == LocationType.CITY) {
            Optional<Location> possibleCountry = locationRepository.findByTypeAndCountryAndTripId(
                LocationType.COUNTRY, locationToCreate.getCountry(), trip.getId()
            );

            if (possibleCountry.isPresent()) {
                Location parentCountry = possibleCountry.get();
                locationToCreate.setParent(parentCountry);

                if (parentCountry.getChildren() == null) {
                    parentCountry.setChildren(new ArrayList<>());
                }
                parentCountry.getChildren().add(locationToCreate);
            }
        } else if (locationToCreate.getType() == LocationType.ADDRESS) {
            Optional<Location> possibleCity = locationRepository.findByTypeAndCityAndTripId(
                LocationType.CITY, locationToCreate.getCity(), trip.getId()
            );

            if (possibleCity.isPresent()) {
                Location parentCity = possibleCity.get();
                locationToCreate.setParent(parentCity);

                if (parentCity.getChildren() == null) {
                    parentCity.setChildren(new ArrayList<>());
                }
                parentCity.getChildren().add(locationToCreate);
            }
        } else if (locationToCreate.getType() == LocationType.COUNTRY) {
            locationToCreate.setParent(null);
        }

        // Orphan logic
        Location savedLocation = locationRepository.save(locationToCreate);

        if (locationToCreate.getType() == LocationType.CITY) {
            List<Location> orphanedAddresses = locationRepository.findByTripIdAndTypeAndCity(
                savedLocation.getTrip().getId(), LocationType.ADDRESS, savedLocation.getCity()
            );

            if (!orphanedAddresses.isEmpty()) {
                for (Location address : orphanedAddresses) {
                    address.setParent(savedLocation);
                }

                savedLocation.setChildren(orphanedAddresses);
                locationRepository.saveAll(orphanedAddresses);
            }
        } else if (locationToCreate.getType() == LocationType.COUNTRY) {
            List<Location> orphanedCities = locationRepository.findByTripIdAndTypeAndCountry(
                savedLocation.getTrip().getId(), LocationType.CITY, savedLocation.getCountry()
            );

            if (!orphanedCities.isEmpty()) {
                for (Location address : orphanedCities) {
                    address.setParent(savedLocation);
                }

                savedLocation.setChildren(orphanedCities);
                locationRepository.saveAll(orphanedCities);
            }
        }

        return locationMapper.entityToLocationDto(savedLocation);
    }
}
