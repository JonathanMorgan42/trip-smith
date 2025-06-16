package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.transportation.TransportationCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.transportation.TransportationDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Transportation;
import at.ac.tuwien.sepr.groupphase.backend.entity.Trip;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.mapper.TransportationMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.TransportationRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.TransportationService;
import at.ac.tuwien.sepr.groupphase.backend.service.TripService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.lang.invoke.MethodHandles;
import java.util.List;

@Service
@Validated
@RequiredArgsConstructor
public class TransportationServiceImpl implements TransportationService {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final TransportationMapper transportationMapper;
    private final TripService tripService;
    private final TransportationRepository transportationRepository;

    @Override
    public TransportationDto createTransportation(@NotNull Long tripId, @Valid TransportationCreateDto transportationCreateDto)
        throws NotFoundException, AccessDeniedException {
        LOGGER.trace("Creating transportation {}", transportationCreateDto);
        tripService.checkGeneralAccess(tripId);

        Transportation transportationToCreate = transportationMapper.transportationCreateDtoToEntity(transportationCreateDto);
        Trip trip = tripService.getTripEntityById(tripId);
        transportationToCreate.setTrip(trip);
        //TODO temporary that frontend works,
        transportationToCreate.setEncodedPolyline("test");
        transportationToCreate.setDurationSeconds(12);
        transportationToCreate.setDistanceMeters(12);

        try {
            Transportation saved = transportationRepository.save(transportationToCreate);
            LOGGER.debug("Successfully created transportation with id {}", saved.getId());
            return transportationMapper.entityToTransportationDto(saved);
        } catch (Exception e) {
            LOGGER.error("Failed to save transportation for trip {}: {}", tripId, e.getMessage());
            throw new RuntimeException("Failed to create transportation", e);
        }
    }

    @Override
    public TransportationDto getTransportationById(Long transportationId) throws NotFoundException, AccessDeniedException {
        LOGGER.trace("Getting transportation by id {}", transportationId);
        Transportation transportation = transportationRepository.findById(transportationId)
            .orElseThrow(() -> new NotFoundException("Transportation not found with id: " + transportationId));
        tripService.checkGeneralAccess(transportation.getTrip().getId());
        return transportationMapper.entityToTransportationDto(transportation);

    }

    @Override
    public List<TransportationDto> getTransportationsByTripId(Long tripId) throws NotFoundException, AccessDeniedException {
        tripService.checkGeneralAccess(tripId);
        LOGGER.trace("Getting transportations for trip {}", tripId);

        List<Transportation> transportations = transportationRepository.findByTripId(tripId);
        return transportations.stream()
            .map(transportationMapper::entityToTransportationDto)
            .toList();
    }

}
