package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.location.LocationCountryDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.location.LocationCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.location.LocationDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.location.LocationUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.note.NoteDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.trip.TripDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Location;
import at.ac.tuwien.sepr.groupphase.backend.entity.LocationType;
import at.ac.tuwien.sepr.groupphase.backend.entity.Trip;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.mapper.LocationMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.LocationRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.LocationService;
import at.ac.tuwien.sepr.groupphase.backend.service.TripService;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.lang.invoke.MethodHandles;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Validated
@RequiredArgsConstructor
public class LocationServiceImpl implements LocationService {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final LocationRepository locationRepository;
    private final LocationMapper locationMapper;
    private final TripService tripService;

    @Override
    public LocationDto createLocation(@NotNull Long tripId, @Valid LocationCreateDto createDto) {
        LOGGER.trace("Creating location {}", createDto);
        Location locationToCreate = locationMapper.locationCreateDtoToEntity(createDto);
        Trip trip = tripService.getTripEntityById(tripId);
        locationToCreate.setTrip(trip);

        if (locationToCreate.getType() == LocationType.PLACE) {
            setCity(locationToCreate, trip);
        } else if (locationToCreate.getType() == LocationType.CITY) {
            setCountry(locationToCreate, trip);
        } else if (locationToCreate.getType() == LocationType.COUNTRY) {
            locationToCreate.setParent(null);
            locationRepository.save(locationToCreate);
        }

        if (locationToCreate.getType() == LocationType.PLACE && locationToCreate.getParent() == null) {
            locationRepository.save(locationToCreate);
        }

        return locationMapper.entityToLocationDto(locationToCreate);
    }

    @Override
    public NoteDto getNoteOfLocation(Long id) throws NotFoundException, AccessDeniedException {
        LOGGER.trace("Getting note for location with id {}", id);
        Location location = getLocationById(id);
        Trip trip = location.getTrip();

        tripService.checkGeneralAccess(trip);

        return locationMapper.toNoteDtoFromLocation(location);
    }

    @Override
    public NoteDto setNoteOfLocation(Long id, NoteDto setNoteDto) throws AccessDeniedException, NotFoundException {
        LOGGER.trace("Setting note for location with id {}", id);
        Location location = getLocationById(id);
        Trip trip = location.getTrip();

        tripService.checkGeneralAccess(trip);

        locationMapper.updateLocationWithNote(setNoteDto, location);
        return locationMapper.toNoteDtoFromLocation(locationRepository.save(location));
    }

    private Location getLocationById(Long id) throws NotFoundException {
        return locationRepository.findById(id).orElseThrow(() -> new NotFoundException("Could not find location with id " + id));
    }

    private void setCity(Location locationToCreate, Trip trip) {
        if (locationToCreate.getCity() == null) {
            setCountry(locationToCreate, trip);
            return;
        }

        Optional<Location> possibleCity =
            locationRepository.findByTypeAndCityAndTripId(LocationType.CITY, locationToCreate.getCity(), trip.getId()).stream()
                .filter(
                    city -> datesWithinRange(locationToCreate.getStartDate(), locationToCreate.getEndDate(), city.getStartDate(), city.getEndDate()))
                .findFirst();

        possibleCity.ifPresentOrElse(
            city -> {
                setParentAndChild(city, locationToCreate);
                locationRepository.save(city);
            },
            () -> {
                List<Location> possibleOverlappingCities =
                    locationRepository.findByTypeAndCityAndTripId(LocationType.CITY, locationToCreate.getCity(), trip.getId()).stream()
                        .filter(
                            city -> datesOverlap(locationToCreate.getStartDate(), locationToCreate.getEndDate(), city.getStartDate(),
                                city.getEndDate()))
                        .toList();

                if (possibleOverlappingCities.isEmpty()) {
                    Location cityToCreate = locationMapper.locationToCityLocation(locationToCreate);
                    setParentAndChild(cityToCreate, locationToCreate);
                    setCountry(cityToCreate, trip);
                    createLocationAutomatically(cityToCreate);
                } else if (possibleOverlappingCities.size() == 1) {
                    Location city = possibleOverlappingCities.getFirst();
                    setParentAndChild(city, locationToCreate);
                    updateParentDatesAutomatically(locationToCreate);
                    updateParentDatesAutomatically(city);
                    locationRepository.save(city.getParent());
                } else {
                    mergeLocations(locationToCreate, possibleOverlappingCities, trip);
                }
            }
        );
    }

    private void setCountry(Location locationToCreate, Trip trip) {
        if (locationToCreate.getCountry() == null) {
            return;
        }

        Optional<Location> possibleCountry =
            locationRepository.findByTypeAndCountryAndTripId(LocationType.COUNTRY, locationToCreate.getCountry(), trip.getId()).stream()
                .filter(
                    country -> datesWithinRange(locationToCreate.getStartDate(), locationToCreate.getEndDate(), country.getStartDate(), country.getEndDate()))
                .findFirst();

        possibleCountry.ifPresentOrElse(
            country -> {
                setParentAndChild(country, locationToCreate);
                locationRepository.save(country);
            },
            () -> {
                List<Location> possibleOverlappingCountries =
                    locationRepository.findByTypeAndCountryAndTripId(LocationType.COUNTRY, locationToCreate.getCountry(), trip.getId()).stream()
                        .filter(
                            country -> datesOverlap(locationToCreate.getStartDate(), locationToCreate.getEndDate(), country.getStartDate(),
                                country.getEndDate()))
                        .toList();

                if (possibleOverlappingCountries.isEmpty()) {
                    Location countryToCreate = locationMapper.locationToCountryLocation(locationToCreate);
                    setParentAndChild(countryToCreate, locationToCreate);
                    createLocationAutomatically(countryToCreate);
                } else if (possibleOverlappingCountries.size() == 1) {
                    Location country = possibleOverlappingCountries.getFirst();
                    setParentAndChild(country, locationToCreate);
                    updateParentDatesAutomatically(locationToCreate);
                    locationRepository.save(country);
                } else {
                    mergeLocations(locationToCreate, possibleOverlappingCountries, trip);
                }
            }
        );
    }

    private void mergeLocations(Location locationToCreate, List<Location> overlappingLocations, Trip trip) {
        LOGGER.trace("Merging locations {} of trip {} because of {}", overlappingLocations, trip, locationToCreate);
        LocalDate newStart = locationToCreate.getStartDate();
        LocalDate newEnd = locationToCreate.getEndDate();

        for (Location location : overlappingLocations) {
            LocalDate startDate = location.getStartDate();
            LocalDate endDate = location.getEndDate();
            if (startDate.isBefore(newStart)) {
                newStart = startDate;
            }
            if (endDate.isAfter(newEnd)) {
                newEnd = endDate;
            }
        }

        if (overlappingLocations.getFirst().getType().equals(LocationType.CITY)) {
            Location countryToCreate = locationMapper.locationToCustomCountryLocation(locationToCreate, newStart, newEnd);
            Location cityToCreate = locationMapper.locationToCustomCityLocation(locationToCreate, newStart, newEnd);

            setParentAndChild(countryToCreate, cityToCreate);
            setParentAndChild(cityToCreate, locationToCreate);

            locationRepository.save(countryToCreate);
            locationRepository.save(cityToCreate);

            overlappingLocations.forEach(
                location -> {
                    if (location.getChildren() != null) {
                        setParentAndChildren(cityToCreate, location.getChildren());
                    }
                }
            );

            locationRepository.save(countryToCreate);

            List<Location> parentLocations = overlappingLocations.stream()
                .map(Location::getParent)
                .filter(Objects::nonNull)
                .toList();

            parentLocations.forEach(
                location -> {
                    location.getChildren().forEach(
                        child -> {
                            child.setChildren(null);
                        }
                    );
                }
            );

            locationRepository.deleteAll(parentLocations);
        } else if (overlappingLocations.getFirst().getType().equals(LocationType.COUNTRY)) {
            Location countryToCreate = locationMapper.locationToCustomCountryLocation(locationToCreate, newStart, newEnd);

            setParentAndChild(countryToCreate, locationToCreate);

            locationRepository.save(countryToCreate);

            overlappingLocations.forEach(
                location -> {
                    if (location.getChildren() != null) {
                        setParentAndChildren(countryToCreate, location.getChildren());
                    }
                }
            );

            locationRepository.save(countryToCreate);


            overlappingLocations.forEach(
                location -> {
                    location.setChildren(null);
                }
            );

            locationRepository.deleteAll(overlappingLocations);
        }
    }

    private void setParentAndChildren(Location parent, List<Location> children) {
        children.forEach(
            child -> {
                Optional<Location> freshChild = locationRepository.findById(child.getId());
                freshChild.ifPresent(
                    location -> setParentAndChild(parent, location)
                );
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

    // Everytime a country needs to be deleted automatically by the system we call this function to log that this occurs.
    // We need to delete countries automatically when it has no children left after a deletion of a location.
    private void deleteCountryAutomatically(Long id) {
        LOGGER.trace("Deleting country automatically with id: {}", id);
        locationRepository.deleteById(id);
    }

    private boolean datesOverlap(LocalDate start1, LocalDate end1, LocalDate start2, LocalDate end2) {
        return !start1.isAfter(end2) && !start2.isAfter(end1) || start1.isEqual(end2) || start2.isEqual(end1);
    }

    private boolean datesWithinRange(LocalDate start1, LocalDate end1, LocalDate start2, LocalDate end2) {
        return !start1.isBefore(start2) && !end1.isAfter(end2);
    }

    @Override
    public List<LocationCountryDto> getLocationsByTripId(@NotNull Long tripId) throws NotFoundException {
        LOGGER.info("Retrieving locations by trip id {}", tripId);
        TripDetailDto trip = tripService.getTripById(tripId);
        if (trip == null) {
            throw new NotFoundException("Trip not found");
        }

        List<Location> countryLocations = locationRepository.findByTripIdAndType(tripId, LocationType.COUNTRY);

        List<LocationCountryDto> countryDtos = new ArrayList<>(countryLocations.stream()
            .map(locationMapper::entityToLocationCountryDto)
            .toList());

        List<Location> orphanPlaces = locationRepository.findByTripIdAndTypeAndParentIsNull(tripId, LocationType.PLACE);

        if (!orphanPlaces.isEmpty()) {
            LocationCountryDto orphanCountry = new LocationCountryDto(
                null,
                tripId,
                0.0,
                0.0,
                "orphans",
                null,
                null,
                LocationType.COUNTRY,
                orphanPlaces.stream()
                    .map(locationMapper::entityToLocationCityDto)
                    .collect(Collectors.toList())
            );
            countryDtos.add(orphanCountry);
        }

        return countryDtos;
    }

    @Override
    @Transactional
    public void deleteLocation(@NotNull Long id) throws NotFoundException, DataIntegrityViolationException {
        LOGGER.trace("Deleting location with id {}", id);
        Location location = getLocationEntityById(id);
        LocationType type = location.getType();
        Location parent;
        if (type == LocationType.CITY || type == LocationType.PLACE) {
            parent = location.getParent();
            if (parent != null) {
                parent.getChildren().remove(location);
                location.setParent(null);
            }
            locationRepository.deleteById(id);
        } else {
            throw new DataIntegrityViolationException("Location of type " + type + " cannot be manually deleted");
        }
        if (parent != null && parent.getChildren().isEmpty()) {
            deleteCountryAutomatically(parent.getId());
        }
    }


    private Location getLocationEntityById(Long id) throws NotFoundException {
        return locationRepository.findById(id).orElseThrow(() -> new NotFoundException("Could not find location with id " + id));
    }

    @Override
    public LocationDto updateLocation(@NotNull Long id, @Valid LocationUpdateDto locationUpdateDto) throws NotFoundException {
        LOGGER.trace("Updating location {}", locationUpdateDto);
        Location toUpdate = getLocationEntityById(id);
        Location newLocation = locationMapper.updateDtoToLocation(locationUpdateDto);
        newLocation.setId(id);
        newLocation.setTrip(toUpdate.getTrip());
        newLocation.setParent(toUpdate.getParent());
        newLocation.setChildren(toUpdate.getChildren());

        Location parent = toUpdate.getParent();
        if (parent != null && !datesWithinRange(newLocation.getStartDate(), newLocation.getEndDate(), parent.getStartDate(), parent.getEndDate())) {
            updateParentDatesAutomatically(newLocation);
            updateParentDatesAutomatically(parent);
            locationRepository.save(parent);
            if (parent.getParent() != null) {
                locationRepository.save(parent.getParent());
            }
        }
        return locationMapper.entityToLocationDto(locationRepository.save(newLocation));
    }

    private void updateParentDatesAutomatically(Location location) {
        Location parent = location.getParent();
        if (parent == null) {
            return;
        }

        LocalDate newStart = parent.getStartDate();
        LocalDate newEnd = parent.getEndDate();
        if (location.getStartDate().isBefore(parent.getStartDate())) {
            newStart = location.getStartDate();
        }
        if (location.getEndDate().isAfter(parent.getEndDate())) {
            newEnd = location.getEndDate();
        }

        if (!newStart.equals(parent.getStartDate()) || !newEnd.equals(parent.getEndDate())) {
            LOGGER.trace("Automatically updating dates of {}", parent);
            parent.setStartDate(newStart);
            parent.setEndDate(newEnd);
        }
    }
}
