package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TripDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TripUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Trips;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.repository.TripRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.TripService;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.invoke.MethodHandles;
import java.nio.file.AccessDeniedException;

@Service
public class TripServiceImpl implements TripService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final TripRepository tripRepository;
    private final UserService userService;

    @Autowired
    public TripServiceImpl(TripRepository tripRepository, UserService userService) {
        this.tripRepository = tripRepository;
        this.userService = userService;
    }

    @Override
    @Transactional
    public Trips createTrip(Trips trip) {
        LOGGER.debug("Creating trip {}", trip);
        if (trip == null) {
            throw new IllegalArgumentException("Trip must not be null");
        }

        if (trip.getStartDate() == null || trip.getEndDate() == null) {
            throw new IllegalArgumentException("Start date and end date must not be null");
        }

        if (trip.getEndDate().isBefore(trip.getStartDate())) {
            throw new IllegalArgumentException("End date must be after start date");
        }

        if (trip.getName() == null || trip.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Trip name must not be empty");
        }

        if (trip.getName().length() > 100) {
            throw new IllegalArgumentException("Trip name must not exceed 100 characters");
        }

        return tripRepository.save(trip);
    }

    @Override
    @Transactional(readOnly = true)
    public Trips getTripById(Long id) {
        LOGGER.debug("Getting trip with id {}", id);
        if (id == null) {
            throw new IllegalArgumentException("ID must not be null");
        }
        return tripRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Could not find trip with id " + id));
    }


    @Override
    @Transactional
    public TripDetailDto updateTrip(TripUpdateDto updateDto) throws AccessDeniedException {
        LOGGER.debug("Updating trip {}", updateDto);
        Trips tripToUpdate = getTripById(updateDto.id());
        if (tripToUpdate != null) {
            String email = SecurityContextHolder.getContext().getAuthentication().getName();
            User currentUser = userService.findUserByEmail(email);
            if(!tripToUpdate.getOwner().equals(currentUser)) {
                throw new AccessDeniedException("You do not have permission to update this trip");
            }
            tripToUpdate.setName(updateDto.name());
            tripToUpdate.setStartDate(updateDto.startDate());
            tripToUpdate.setEndDate(updateDto.endDate());

            //TODO: finish
        }
        return null;
    }


}