package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.entity.Trips;
import at.ac.tuwien.sepr.groupphase.backend.repository.TripRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.TripService;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.invoke.MethodHandles;
import java.util.Optional;

@Service
public class TripServiceImpl implements TripService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final TripRepository tripRepository;

    @Autowired
    public TripServiceImpl(TripRepository tripRepository) {
        this.tripRepository = tripRepository;
    }

    @Override
    @Transactional
    public Trips createTrip(Trips trip) {
        LOGGER.debug("Creating trip {}", trip);
        if (trip == null) {
            throw new IllegalArgumentException("Trip must not be null");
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
        return tripRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Could not find trip with id " + id));
    }
}