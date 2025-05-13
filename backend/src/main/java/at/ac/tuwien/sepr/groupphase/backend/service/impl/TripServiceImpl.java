package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TripCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TripDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TripUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Trip;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.mapper.TripMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.TripRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.TripService;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.lang.invoke.MethodHandles;
import java.util.List;
import java.util.stream.Collectors;

// TODO: no transactional, @Valid, validator sollte nicht existieren, @NotNull
@Service
public class TripServiceImpl implements TripService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final TripRepository tripRepository;
    private final UserService userService;
    private final TripMapper tripMapper;

    @Autowired
    public TripServiceImpl(TripRepository tripRepository, UserService userService, TripMapper tripMapper) {
        this.tripRepository = tripRepository;
        this.userService = userService;
        this.tripMapper = tripMapper;
    }

    @Override
    public TripDetailDto createTrip(@Valid TripCreateDto createDto) {
        LOGGER.trace("Creating trip {}", createDto);
        User currentUser = userService.getCurrentUser();
        Trip tripToCreate = tripMapper.tripCreateDtoToEntity(createDto);
        tripToCreate.setOwner(currentUser);

        try {
            Trip result = tripRepository.save(tripToCreate);
            return tripMapper.entityToTripDetailDto(result);
        } catch (DataIntegrityViolationException e) {
            throw new ValidationException("An unexpected data integrity exception occurred", List.of(e.getMessage()));
        }
    }

    @Override
    public TripDetailDto getTripById(Long id) throws NotFoundException {
        LOGGER.trace("Getting trip with id {}", id);

        if (id == null) {
            throw new IllegalArgumentException("ID must not be null");
        }

        return tripMapper.entityToTripDetailDto(tripRepository.findById(id).orElseThrow(() -> new NotFoundException("Could not find trip with id " + id)));
    }

    private Trip getTripEntityById(Long id) throws NotFoundException {
        return tripRepository.findById(id).orElseThrow(() -> new NotFoundException("Could not find trip with id " + id));
    }


    @Override
    public TripDetailDto updateTrip(@Valid TripUpdateDto updateDto) throws AccessDeniedException, ValidationException, NotFoundException {
        LOGGER.trace("Updating trip {}", updateDto);
        Trip tripToUpdate = getTripEntityById(updateDto.id());
        User currentUser = userService.getCurrentUser();
        if (!tripToUpdate.getOwner().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("You do not have permission to update this trip");
        }
        tripMapper.tripUpdateDtoToUpdatedTrip(updateDto, tripToUpdate);
        try {
            Trip result = tripRepository.save(tripToUpdate);
            return tripMapper.entityToTripDetailDto(result);
        } catch (DataIntegrityViolationException e) {
            throw new ValidationException("An unexpected data integrity exception occurred", List.of(e.getMessage()));
        }

    }

    @Override
    public List<TripDetailDto> getTripsForUser() {
        LOGGER.trace("Getting trips for user {}", userService.getCurrentUser().getId());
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