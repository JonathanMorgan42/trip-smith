package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.location.LocationCountryDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.location.LocationCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.location.LocationDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.location.LocationUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.note.NoteDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.trip.TripDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Location;
import at.ac.tuwien.sepr.groupphase.backend.entity.LocationType;
import at.ac.tuwien.sepr.groupphase.backend.entity.Note;
import at.ac.tuwien.sepr.groupphase.backend.entity.Trip;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.mapper.LocationMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.LocationRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.DocumentsService;
import at.ac.tuwien.sepr.groupphase.backend.service.LocationService;
import at.ac.tuwien.sepr.groupphase.backend.service.NoteService;
import at.ac.tuwien.sepr.groupphase.backend.service.TripNotificationsService;
import at.ac.tuwien.sepr.groupphase.backend.service.TripService;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.ValidationException;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@Validated
@RequiredArgsConstructor
public class LocationServiceImpl implements LocationService {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final LocationRepository locationRepository;
    private final LocationMapper locationMapper;
    private final TripService tripService;
    private final TripNotificationsService notificationsService;
    private final DocumentsService documentsService;
    private final NoteService noteService;
    private final UserService userService;

    @Override
    public LocationDto createLocation(@NotNull Long tripId, @Valid LocationCreateDto createDto) {
        LOGGER.trace("Creating location {}", createDto);
        Location locationToCreate = locationMapper.locationCreateDtoToEntity(createDto);
        Trip trip = tripService.getTripEntityById(tripId);
        checkTripDateConstraint(trip, locationToCreate);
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

        notificationsService.sendNotification(tripId, new TripNotification(TripNotificationType.CREATE, TripNotificationTarget.LOCATION));
        return locationMapper.entityToLocationDto(locationToCreate);
    }

    @Override
    public NoteDto getNoteOfLocation(Long id) throws NotFoundException, AccessDeniedException {
        LOGGER.trace("Getting note for location with id {}", id);
        Location location = getLocationById(id);
        tripService.checkGeneralAccess(location.getTrip().getId());
        return locationMapper.toNoteDtoFromLocation(location);
    }

    @Override
    public NoteDto setNoteOfLocation(Long id, NoteDto setNoteDto) throws AccessDeniedException, NotFoundException {
        LOGGER.trace("Setting note for location with id {}", id);
        Location location = getLocationById(id);
        tripService.checkGeneralAccess(location.getTrip().getId());
        if (location.getNote() != null && noteService.isLockedForUser(location.getNote().getId(), userService.getCurrentUser())) {
            throw new AccessDeniedException("Note is currently being edited by other User");
        }
        location.getNote().setContent(setNoteDto.content());
        NoteDto result = locationMapper.toNoteDtoFromLocation(locationRepository.save(location));
        this.notificationsService.sendNotification(location.getTrip().getId(), new TripNotification(TripNotificationType.UPDATE, TripNotificationTarget.NOTE));
        return result;
    }

    private Location getLocationById(Long id) throws NotFoundException {
        return locationRepository.findById(id).orElseThrow(() -> new NotFoundException("Could not find location with id " + id));
    }

    private void setCity(Location locationToCreate, Trip trip) {
        if (locationToCreate.getCity() == null) {
            setCountry(locationToCreate, trip);
            return;
        }

        List<Location> possibleCityList =
            locationRepository.findCityWithinDateRange(locationToCreate.getCity(), trip.getId(),
                locationToCreate.getStartDate(), locationToCreate.getEndDate());

        Optional<Location> possibleCity = possibleCityList.stream().findFirst();

        possibleCity.ifPresentOrElse(
            city -> {
                if (possibleCityList.size() > 1) {
                    mergeLocations(locationToCreate, possibleCityList, trip, true);
                } else {
                    setParentAndChild(city, locationToCreate);
                    locationRepository.save(city);
                }
            },
            () -> {
                List<Location> possibleOverlappingCities =
                    locationRepository.findOverlappingCities(locationToCreate.getCity(), trip.getId(), locationToCreate.getStartDate(),
                        locationToCreate.getEndDate());

                if (possibleOverlappingCities.isEmpty()) {
                    Location cityToCreate = locationMapper.locationToCityLocation(locationToCreate);
                    cityToCreate.setNote(new Note());
                    setParentAndChild(cityToCreate, locationToCreate);
                    setCountry(cityToCreate, trip);
                } else if (possibleOverlappingCities.size() == 1) {
                    Location city = possibleOverlappingCities.getFirst();
                    setParentAndChild(city, locationToCreate);
                    updateParentDates(locationToCreate);
                    updateParentDates(city);
                    locationRepository.save(city.getParent());
                } else {
                    mergeLocations(locationToCreate, possibleOverlappingCities, trip, true);
                }
            }
        );
    }

    private void setCountry(Location locationToCreate, Trip trip) {
        if (locationToCreate.getCountry() == null) {
            return;
        }

        List<Location> possibleCountryList =
            locationRepository.findCountryWithinDateRange(locationToCreate.getCountry(), trip.getId(),
                locationToCreate.getStartDate(), locationToCreate.getEndDate());

        Optional<Location> possibleCountry = possibleCountryList.stream().findFirst();
        possibleCountry.ifPresentOrElse(
            country -> {
                if (possibleCountryList.size() > 1) {
                    mergeLocations(locationToCreate, possibleCountryList, trip, true);
                } else {
                    setParentAndChild(country, locationToCreate);
                    locationRepository.save(country);
                }
            },
            () -> {
                List<Location> possibleOverlappingCountries =
                    locationRepository.findOverlappingCountries(locationToCreate.getCountry(), trip.getId(),
                        locationToCreate.getStartDate(), locationToCreate.getEndDate());

                if (possibleOverlappingCountries.isEmpty()) {
                    Location countryToCreate = locationMapper.locationToCountryLocation(locationToCreate);
                    countryToCreate.setNote(new Note());
                    setParentAndChild(countryToCreate, locationToCreate);
                    locationRepository.save(countryToCreate);
                } else if (possibleOverlappingCountries.size() == 1) {
                    Location country = possibleOverlappingCountries.getFirst();
                    setParentAndChild(country, locationToCreate);
                    updateParentDates(locationToCreate);
                    locationRepository.save(country);
                } else {
                    mergeLocations(locationToCreate, possibleOverlappingCountries, trip, true);
                }
            }
        );
    }

    private LocalDate[] findMinStartAndMaxEndDates(Location location, List<Location> locations) {
        LocalDate minStart = location.getStartDate();
        LocalDate maxEnd = location.getEndDate();

        for (Location loc : locations) {
            LocalDate startDate = loc.getStartDate();
            LocalDate endDate = loc.getEndDate();
            if (startDate.isBefore(minStart)) {
                minStart = startDate;
            }
            if (endDate.isAfter(maxEnd)) {
                maxEnd = endDate;
            }

            if (loc.getParent() != null) {
                if (loc.getParent().getStartDate().isBefore(minStart)) {
                    minStart = loc.getParent().getStartDate();
                }
                if (loc.getParent().getEndDate().isAfter(maxEnd)) {
                    maxEnd = loc.getParent().getEndDate();
                }
            }
        }

        return new LocalDate[] {minStart, maxEnd};
    }

    private void mergeLocations(Location newLocation, List<Location> overlappingLocations, Trip trip, boolean isOnCreate) {
        LOGGER.trace("Merging locations {} of trip {} because of {}", overlappingLocations, trip.getId(), newLocation);
        LocalDate[] dates = findMinStartAndMaxEndDates(newLocation, overlappingLocations);
        LocalDate newStart = dates[0];
        LocalDate newEnd = dates[1];

        if (isOnCreate) {
            if (overlappingLocations.getFirst().getType().equals(LocationType.CITY)) {
                mergePlacesOnCreate(newLocation, overlappingLocations, newStart, newEnd);
            } else if (overlappingLocations.getFirst().getType().equals(LocationType.COUNTRY)) {
                mergeCitiesOnCreate(newLocation, overlappingLocations, newStart, newEnd);
            }
        } else {
            if (overlappingLocations.getFirst().getType().equals(LocationType.CITY)) {
                mergePlacesOnUpdate(newLocation, overlappingLocations, newStart, newEnd);
            } else if (overlappingLocations.getFirst().getType().equals(LocationType.COUNTRY)) {
                mergeCitiesOnUpdate(newLocation, overlappingLocations, newStart, newEnd);
            }
        }

    }

    private void mergePlacesOnCreate(Location newLocation, List<Location> overlappingLocations, LocalDate newStart, LocalDate newEnd) {
        Location countryToCreate = locationMapper.locationToCustomCountryLocation(newLocation, newStart, newEnd);
        Location cityToCreate = locationMapper.locationToCustomCityLocation(newLocation, newStart, newEnd);

        setParentAndChild(countryToCreate, cityToCreate);
        setParentAndChild(cityToCreate, newLocation);

        String mergedCityNotes = mergeNotesByType(overlappingLocations, LocationType.CITY);
        String mergedCountryNotes = mergeNotesByType(
            overlappingLocations.stream()
                .map(Location::getParent)
                .filter(Objects::nonNull)
                .distinct()
                .toList(),
            LocationType.COUNTRY);

        cityToCreate.setNote(new Note(mergedCityNotes != null && !mergedCityNotes.isBlank() ? mergedCityNotes : null));
        countryToCreate.setNote(new Note(mergedCountryNotes != null && !mergedCountryNotes.isBlank() ? mergedCountryNotes : null));


        locationRepository.save(countryToCreate);
        locationRepository.save(cityToCreate);

        overlappingLocations.forEach(
            location -> {
                if (location.getChildren() != null) {
                    setParentAndChildren(cityToCreate, location.getChildren());
                }

                try {
                    documentsService.moveLocationDocuments(
                        location.getTrip().getId(),
                        location.getId(),
                        cityToCreate.getId()
                    );
                } catch (IOException e) {
                    LOGGER.error("Failed to move documents from location {} to {}", location.getId(), countryToCreate.getId(), e);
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
                if (location.getChildren() != null) {
                    location.getChildren().forEach(
                        child -> {
                            child.setChildren(null);
                            if (overlappingLocations.stream().map(Location::getId).noneMatch(id -> id.equals(child.getId()))) {
                                setParentAndChild(countryToCreate, child);
                                locationRepository.save(countryToCreate);
                            }
                        }
                    );
                }

                try {
                    documentsService.moveLocationDocuments(
                        location.getTrip().getId(),
                        location.getId(),
                        countryToCreate.getId()
                    );
                } catch (IOException e) {
                    LOGGER.error("Failed to move documents from location {} to {}", location.getId(), countryToCreate.getId(), e);
                }

                locationRepository.save(location);
            }
        );


        locationRepository.deleteAll(parentLocations);
    }

    private void mergeCitiesOnCreate(Location newLocation, List<Location> overlappingLocations, LocalDate newStart, LocalDate newEnd) {
        Location countryToCreate = locationMapper.locationToCustomCountryLocation(newLocation, newStart, newEnd);

        setParentAndChild(countryToCreate, newLocation);

        String mergedCountryNotes = mergeNotesByType(overlappingLocations, LocationType.COUNTRY);
        countryToCreate.setNote(new Note(mergedCountryNotes != null && !mergedCountryNotes.isBlank() ? mergedCountryNotes : null));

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
                try {
                    documentsService.moveLocationDocuments(
                        location.getTrip().getId(),
                        location.getId(),
                        countryToCreate.getId()
                    );
                } catch (IOException e) {
                    LOGGER.error("Failed to move documents from location {} to {}", location.getId(), countryToCreate.getId(), e);
                }

                locationRepository.save(location);
            }
        );

        locationRepository.deleteAll(overlappingLocations);
    }

    private void mergePlacesOnUpdate(Location newLocation, List<Location> overlappingLocations, LocalDate newStart, LocalDate newEnd) {
        Location countryToCreate = locationMapper.locationToCustomCountryLocation(newLocation, newStart, newEnd);
        Location cityToCreate = locationMapper.locationToCustomCityLocation(newLocation, newStart, newEnd);

        locationRepository.save(countryToCreate);
        locationRepository.save(cityToCreate);

        newLocation.setParent(cityToCreate);
        cityToCreate.setParent(countryToCreate);
        locationRepository.save(newLocation);
        locationRepository.save(cityToCreate);

        cityToCreate.getChildren().add(newLocation);
        countryToCreate.getChildren().add(cityToCreate);
        locationRepository.save(cityToCreate);
        locationRepository.save(countryToCreate);

        String mergedCityNotes = mergeNotesByType(overlappingLocations, LocationType.CITY);
        String mergedCountryNotes = mergeNotesByType(
            overlappingLocations.stream()
                .map(Location::getParent)
                .filter(Objects::nonNull)
                .distinct()
                .toList(),
            LocationType.COUNTRY);

        cityToCreate.setNote(new Note(mergedCityNotes != null && !mergedCityNotes.isBlank() ? mergedCityNotes : null));
        countryToCreate.setNote(new Note(mergedCountryNotes != null && !mergedCountryNotes.isBlank() ? mergedCountryNotes : null));
        locationRepository.save(cityToCreate);
        locationRepository.save(countryToCreate);

        moveChildrenFromParentsToNewParent(cityToCreate, overlappingLocations);

        overlappingLocations.forEach(location -> {
            location.setChildren(null);
            try {
                documentsService.moveLocationDocuments(
                    location.getTrip().getId(),
                    location.getId(),
                    countryToCreate.getId()
                );
            } catch (IOException e) {
                LOGGER.error("Failed to move documents from location {} to {}", location.getId(), countryToCreate.getId(), e);
            }
        });

        locationRepository.save(countryToCreate);

        List<Location> parentLocations = overlappingLocations.stream()
            .map(Location::getParent)
            .filter(Objects::nonNull)
            .toList();

        parentLocations.forEach(
            location -> {
                if (location.getChildren() != null) {
                    location.getChildren().forEach(
                        child -> {
                            child.setChildren(null);
                            if (overlappingLocations.stream().map(Location::getId).noneMatch(id -> id.equals(child.getId()))) {
                                setParentAndChild(countryToCreate, child);
                                locationRepository.save(countryToCreate);
                            }
                        }
                    );
                }

                try {
                    documentsService.moveLocationDocuments(
                        location.getTrip().getId(),
                        location.getId(),
                        countryToCreate.getId()
                    );
                } catch (IOException e) {
                    LOGGER.error("Failed to move documents from location {} to {}", location.getId(), countryToCreate.getId(), e);
                }

                locationRepository.save(location);
            }
        );

        locationRepository.deleteAll(parentLocations);
    }


    private void mergeCitiesOnUpdate(Location newLocation, List<Location> overlappingLocations, LocalDate newStart, LocalDate newEnd) {
        Location countryToCreate = locationMapper.locationToCustomCountryLocation(newLocation, newStart, newEnd);
        locationRepository.save(countryToCreate);

        newLocation.setParent(countryToCreate);
        locationRepository.save(newLocation);

        countryToCreate.getChildren().add(newLocation);
        locationRepository.save(countryToCreate);

        String mergedCountryNotes = mergeNotesByType(overlappingLocations, LocationType.COUNTRY);
        countryToCreate.setNote(new Note(mergedCountryNotes != null && !mergedCountryNotes.isBlank() ? mergedCountryNotes : null));

        locationRepository.save(countryToCreate);

        moveChildrenFromParentsToNewParent(countryToCreate, overlappingLocations);

        // Cities eating up other overlapping cities logic
        List<Location> citiesToDelete = new ArrayList<>();
        Map<Location, List<Location>> childrenToReassign = new HashMap<>();

        for (Location child : countryToCreate.getChildren()) {
            if (datesOverlap(newLocation.getStartDate(), newLocation.getEndDate(), child.getStartDate(), child.getEndDate())
                && !Objects.equals(child.getId(), newLocation.getId())
                && child.getCity().equals(newLocation.getCity())) {
                childrenToReassign.put(child, new ArrayList<>(child.getChildren()));
                citiesToDelete.add(child);
            }
        }

        for (Map.Entry<Location, List<Location>> entry : childrenToReassign.entrySet()) {
            for (Location place : entry.getValue()) {
                setParentAndChild(newLocation, place);
                locationRepository.save(place);
            }
        }

        citiesToDelete.forEach(
            city -> {
                city.setChildren(null);
                locationRepository.save(city);

                if (city.getParent() != null) {
                    city.getParent().getChildren().remove(city);
                    locationRepository.save(city.getParent());
                }
            }
        );
        locationRepository.deleteAll(citiesToDelete);

        overlappingLocations.forEach(
            location -> {
                location.setChildren(null);
                try {
                    documentsService.moveLocationDocuments(
                        location.getTrip().getId(),
                        location.getId(),
                        countryToCreate.getId()
                    );
                } catch (IOException e) {
                    LOGGER.error("Failed to move documents from location {} to {}", location.getId(), countryToCreate.getId(), e);
                }

                locationRepository.save(location);
            });

        locationRepository.deleteAll(overlappingLocations);
    }


    private String mergeNotesByType(List<Location> locations, LocationType type) {
        return locations.stream()
            .filter(loc -> loc.getType() == type && loc.getNote() != null && loc.getNote().getContent() != null && !loc.getNote().getContent().isBlank())
            .map(location -> location.getNote().getContent())
            .collect(Collectors.joining("\n---\n")); // When changing this line you also have to change the DELIMITER in TripLocationEndpointTest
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

    private void moveChildrenFromParentsToNewParent(Location newParent, List<Location> parents) {
        parents.forEach(parent -> {
            Optional<Location> managedParentOpt = locationRepository.findById(parent.getId());
            managedParentOpt.ifPresent(managedParent -> {
                List<Location> children = managedParent.getChildren();
                if (children != null) {
                    children.forEach(child -> {
                        child.setParent(newParent);
                        if (!newParent.getChildren().contains(child)) {
                            newParent.getChildren().add(child);
                        }
                    });
                    managedParent.getChildren().clear();
                }
            });
        });

        locationRepository.save(newParent);
    }


    private void setParentAndChild(Location parentLocation, Location childLocation) {
        childLocation.setParent(parentLocation);
        parentLocation.getChildren().add(childLocation);
    }


    private boolean datesWithinRange(LocalDate start1, LocalDate end1, LocalDate start2, LocalDate end2) {
        return !start1.isBefore(start2) && !end1.isAfter(end2);
    }

    private boolean datesOverlap(LocalDate start1, LocalDate end1, LocalDate start2, LocalDate end2) {
        return !start1.isAfter(end2) && !start2.isAfter(end1);
    }

    @Override
    public List<LocationCountryDto> getLocationsByTripId(@NotNull Long tripId) throws NotFoundException, AccessDeniedException {
        LOGGER.info("Retrieving locations by trip id {}", tripId);
        TripDetailDto trip = tripService.getTripById(tripId);
        if (trip == null) {
            throw new NotFoundException("Trip not found");
        }

        List<Location> countryLocations = locationRepository.findByTripIdAndType(tripId, LocationType.COUNTRY);

        var comparator = Comparator.comparing(Location::getStartDate)
            .thenComparing(Location::getEndDate);

        countryLocations.stream().filter(country -> country.getChildren() != null).forEach(country -> {
            country.getChildren()
                .forEach(city -> {
                        if (city.getType() == LocationType.CITY) {
                            city.setChildren(city.getChildren().stream().sorted(comparator.thenComparing(Location::getLocationName)).toList());
                        }
                    }
                );
            country.setChildren(
                country.getChildren().stream().sorted(comparator.thenComparing(city -> city.getCity() != null ? city.getCity() : city.getLocationName()))
                    .toList());
        });

        List<Location> orphanPlaces = locationRepository.findByTripIdAndTypeAndParentIsNull(tripId, LocationType.PLACE);

        Stream<LocationCountryDto> countryDtos = Stream.concat(
            countryLocations.stream().map(locationMapper::entityToLocationCountryDto),
            orphanPlaces.stream()
                .map(locations -> new LocationCountryDto(
                    null,
                    tripId,
                    0.0,
                    0.0,
                    locations.getLocationName(), // for the sake of sorting algorithm
                    locations.getStartDate(),
                    locations.getEndDate(),
                    LocationType.COUNTRY,
                    List.of(locationMapper.entityToLocationCityDto(locations))
                )));

        return countryDtos
            .sorted(Comparator.comparing(LocationCountryDto::startDate)
                .thenComparing(LocationCountryDto::endDate)
                .thenComparing(LocationCountryDto::country))
            .toList();
    }

    @Override
    @Transactional
    public void deleteLocation(@NotNull Long id) throws NotFoundException, AccessDeniedException {
        LOGGER.trace("Deleting location with id {}", id);
        Location location = getLocationEntityById(id);
        location.setNote(null);
        locationRepository.save(location);
        tripService.checkGeneralAccess(location.getTrip().getId());
        LocationType type = location.getType();
        Location parent;
        parent = location.getParent();
        if (parent != null) {
            parent.getChildren().remove(location);
            location.setParent(null);
        }
        locationRepository.deleteById(id);

        if (parent != null && parent.getChildren().isEmpty()) {
            locationRepository.delete(parent);
        }

        notificationsService.sendNotification(location.getTrip().getId(), new TripNotification(TripNotificationType.DELETE, TripNotificationTarget.LOCATION));
    }

    @Override
    public Location getLocationEntityById(Long id) throws NotFoundException {
        return locationRepository.findById(id).orElseThrow(() -> new NotFoundException("Could not find location with id " + id));
    }

    @Override
    @Transactional
    public LocationDto updateLocation(@NotNull Long id, @Valid LocationUpdateDto locationUpdateDto) throws NotFoundException, AccessDeniedException {
        LOGGER.trace("Updating location {}", locationUpdateDto);
        Location toUpdate = getLocationEntityById(id);
        Trip trip = toUpdate.getTrip();
        tripService.checkGeneralAccess(trip.getId());
        locationMapper.updateLocationFromUpdateDto(locationUpdateDto, toUpdate);
        checkTripDateConstraint(trip, toUpdate);

        Location parent = toUpdate.getParent();
        if (parent != null && !datesWithinRange(toUpdate.getStartDate(), toUpdate.getEndDate(), parent.getStartDate(), parent.getEndDate())) {
            updateParentDates(toUpdate);
            updateParentDates(parent);
            locationRepository.save(parent);
            if (parent.getParent() != null) {
                locationRepository.save(parent.getParent());
            }
        }

        locationRepository.save(toUpdate);
        if (parent != null) {
            if (parent.getType() == LocationType.CITY) {
                List<Location> possibleOverlappingCities =
                    locationRepository.findOverlappingCities(toUpdate.getCity(), trip.getId(), toUpdate.getStartDate(), toUpdate.getEndDate());

                if (possibleOverlappingCities.size() >= 2) {
                    mergeLocations(toUpdate, possibleOverlappingCities, trip, false);
                }
            } else if (parent.getType() == LocationType.COUNTRY && toUpdate.getType() == LocationType.CITY) {
                List<Location> possibleOverlappingCountries =
                    locationRepository.findOverlappingCountries(toUpdate.getCountry(), trip.getId(), toUpdate.getStartDate(), toUpdate.getEndDate());

                mergeLocations(toUpdate, possibleOverlappingCountries, trip, false);
            }
        }
        mergeAllOverlappingCountries(trip);
        LocationDto result = locationMapper.entityToLocationDto(toUpdate);
        notificationsService.sendNotification(result.tripId(), new TripNotification(TripNotificationType.UPDATE, TripNotificationTarget.LOCATION));
        return result;
    }

    private void updateParentDates(Location location) {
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
            parent.setStartDate(newStart);
            parent.setEndDate(newEnd);
        }
    }

    private void checkTripDateConstraint(Trip trip, Location location) throws ValidationException {
        if (!datesWithinRange(location.getStartDate(), location.getEndDate(), trip.getStartDate(), trip.getEndDate())) {
            throw new ValidationException("Start- and end-date of the location must be within the bounds of the trip");
        }
    }

    private void mergeAllOverlappingCountries(Trip trip) {
        List<Location> countries = locationRepository.findByTripIdAndType(trip.getId(), LocationType.COUNTRY);
        List<List<Location>> groupedByCountriesAndOverlappingDates = new ArrayList<>();

        for (Location countryLocation : countries) {
            addCountryToOverlappingGroup(countryLocation, groupedByCountriesAndOverlappingDates);
        }
        for (List<Location> mergeGroup : groupedByCountriesAndOverlappingDates) {
            mergeCountries(mergeGroup);
        }
    }

    private void addCountryToOverlappingGroup(Location country, List<List<Location>> groupedCountries) {
        for (List<Location> overlappingCountries : groupedCountries) {
            if (countryMatchesOverlappingGroup(country, overlappingCountries)) {
                overlappingCountries.add(country);
                return;
            }
        }
        List<Location> newGroup = new ArrayList<>();
        newGroup.add(country);
        groupedCountries.add(newGroup);
    }

    private boolean countryMatchesOverlappingGroup(Location country, List<Location> group) {
        for (Location countryElement : group) {
            if (datesOverlap(country.getStartDate(), country.getEndDate(), countryElement.getStartDate(), countryElement.getEndDate())
                && country.getCountry().equals(countryElement.getCountry())) {
                return true;
            }
        }
        return false;
    }

    private void mergeCountries(List<Location> countriesToMerge) {
        if (countriesToMerge.isEmpty()) {
            return;
        }
        LocalDate earliestStartDate = countriesToMerge.stream().map(Location::getStartDate).min(LocalDate::compareTo).get();
        LocalDate latestEndDate = countriesToMerge.stream().map(Location::getEndDate).max(LocalDate::compareTo).get();
        Location mergedCountry =
            locationRepository.save(locationMapper.locationToCustomCountryLocation(countriesToMerge.getFirst(), earliestStartDate, latestEndDate));
        mergedCountry.setNote(new Note());
        String newNote = mergeNotesByType(countriesToMerge, LocationType.COUNTRY);
        if (newNote != null && !newNote.isBlank()) {
            mergedCountry.getNote().setContent(newNote);
        }

        countriesToMerge.forEach(
            location -> {
                moveAllChildren(location, mergedCountry);
                moveAllDocuments(location, mergedCountry);
            }
        );

        locationRepository.save(mergedCountry);
        locationRepository.deleteAll(countriesToMerge);
    }

    private void moveAllDocuments(Location source, Location target) {
        try {
            documentsService.moveLocationDocuments(
                target.getTrip().getId(),
                target.getId(),
                source.getId()
            );
        } catch (IOException e) {
            LOGGER.error("Failed to move documents from location {} to {}", source.getId(), target.getId(), e);
        }
    }

    private void moveAllChildren(Location source, Location target) {
        if (source.getChildren() != null) {
            for (Location child : source.getChildren()) {
                setParentAndChild(target, child);
                locationRepository.save(child);
                locationRepository.save(target);
            }
            locationRepository.save(source);
        }
    }
}
