package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TripCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TripDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TripUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Trip;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.mapper.TripMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.TripRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.TripService;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.web.embedded.TomcatWebServerFactoryCustomizer;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import org.springframework.transaction.annotation.Transactional;

import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

// TODO: no transactional, @Valid, validator sollte nicht existieren, @NotNull
@Service
public class TripServiceImpl implements TripService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final TripRepository tripRepository;
    private final UserService userService;
    private final Validator validator;
    private final TripMapper tripMapper;
    private final TomcatWebServerFactoryCustomizer tomcatWebServerFactoryCustomizer;

    @Autowired
    public TripServiceImpl(TripRepository tripRepository, UserService userService, Validator validator, TripMapper tripMapper, TomcatWebServerFactoryCustomizer tomcatWebServerFactoryCustomizer) {
        this.tripRepository = tripRepository;
        this.userService = userService;
        this.validator = validator;
        this.tripMapper = tripMapper;
        this.tomcatWebServerFactoryCustomizer = tomcatWebServerFactoryCustomizer;
    }

    @Override
    public TripDetailDto createTrip(TripCreateDto createDto) {
        LOGGER.debug("Creating trip {}", createDto);
        User currentUser = userService.getCurrentUser();
        List<String> validationFailures = new ArrayList<>(validator.validate(createDto).stream().map(ConstraintViolation::getMessage).toList());
        //validationFailures.addAll(validateTripProperties(trip)); TODO
        if (!validationFailures.isEmpty()) {
            LOGGER.debug("Creating trip {}", validationFailures);
            throw new ValidationException("Validation of trip failed", validationFailures);
        }
        Trip tripToCreate = tripMapper.tripCreateDtoToEntity(createDto);
        tripToCreate.setOwner(currentUser);

        try {
            Trip result = tripRepository.save(tripToCreate);
            return tripMapper.entityToTripDetailDto(result);
        } catch (DataIntegrityViolationException e) {
            validationFailures.add(e.getMessage());
            throw new ValidationException("An unexpected data integrity exception occurred", validationFailures);
        }
    }

    @Override
    public TripDetailDto getTripById(Long id) throws NotFoundException {
        LOGGER.debug("Getting trip with id {}", id);

        if (id == null) {
            throw new IllegalArgumentException("ID must not be null");
        }

        return tripMapper.entityToTripDetailDto(tripRepository.findById(id).orElseThrow(() -> new NotFoundException("Could not find trip with id " + id)));
    }

    private Trip getTripEntityById(Long id) throws NotFoundException {
        return tripRepository.findById(id).orElseThrow(() -> new NotFoundException("Could not find trip with id " + id));
    }


    @Override
    public TripDetailDto updateTrip(TripUpdateDto updateDto) throws AccessDeniedException, ValidationException, NotFoundException {
        LOGGER.debug("Updating trip {}", updateDto);
        Trip tripToUpdate = getTripEntityById(updateDto.id());
        User currentUser = userService.getCurrentUser();
        if (!tripToUpdate.getOwner().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("You do not have permission to update this trip");
        }
        tripMapper.tripUpdateDtoToUpdatedTrip(updateDto, tripToUpdate);
        List<String> validationFailures = new ArrayList<>(validator.validate(tripToUpdate).stream().map(ConstraintViolation::getMessage).toList());
        // validationFailures.addAll(validateTripProperties(tripToUpdate)); TODO
        if (!validationFailures.isEmpty()) {
            throw new ValidationException("The validation of the trip failed", validationFailures);
        }
        try {
            Trip result = tripRepository.save(tripToUpdate);
            return tripMapper.entityToTripDetailDto(result);
        } catch (DataIntegrityViolationException e) {
            validationFailures.add(e.getMessage());
            throw new ValidationException("An unexpected data integrity exception occurred", validationFailures);
        }

    }

    private List<String> validateTripProperties(Trip trip) {
        List<String> validationFailures = new ArrayList<>();
        if (trip == null) {
            validationFailures.add("Trip must not be null");
        } else {
            if (trip.getStartDate() == null || trip.getEndDate() == null) {
                validationFailures.add("Start date and end date must not be null");
            } else {
                if (trip.getEndDate().isBefore(trip.getStartDate())) {
                    validationFailures.add("End date must be after start date");
                }
            }

            if (trip.getName() == null || trip.getName().trim().isEmpty()) {
                validationFailures.add("Trip name must not be empty");
            }

            if (trip.getName().length() > 100) {
                throw new IllegalArgumentException("Trip name must not exceed 100 characters");
            }
        }
        return validationFailures;
    }

    @Override
    public List<TripDetailDto> getTripsForUser() {
        User owner = userService.getCurrentUser();
        List<Trip> trips = tripRepository.findByOwner(owner);
        return trips.stream()
            .map(tripMapper::entityToTripDetailDto)
            .collect(Collectors.toList());
    }

    @Override
    public void deleteTrip(Long id) throws NotFoundException, AccessDeniedException { // TODO: return value?
        LOGGER.trace("Delete trip with id {}", id);
        tripRepository.deleteById(id);
    }
}