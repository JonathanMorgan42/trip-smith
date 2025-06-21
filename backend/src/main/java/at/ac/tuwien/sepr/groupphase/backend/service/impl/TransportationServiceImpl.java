package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.googleroutes.GoogleRoutesResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.note.NoteDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.transportation.TransportationCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.transportation.TransportationDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Location;
import at.ac.tuwien.sepr.groupphase.backend.entity.LocationType;
import at.ac.tuwien.sepr.groupphase.backend.entity.Note;
import at.ac.tuwien.sepr.groupphase.backend.entity.Transportation;
import at.ac.tuwien.sepr.groupphase.backend.entity.TransportationMode;
import at.ac.tuwien.sepr.groupphase.backend.entity.Trip;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.mapper.TransportationMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.TransportationRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.GoogleRoutesService;
import at.ac.tuwien.sepr.groupphase.backend.service.LocationService;
import at.ac.tuwien.sepr.groupphase.backend.service.TransportationService;
import at.ac.tuwien.sepr.groupphase.backend.service.TripNotificationsService;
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
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@Validated
@RequiredArgsConstructor
public class TransportationServiceImpl implements TransportationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final TransportationMapper transportationMapper;
    private final TripService tripService;
    private final TransportationRepository transportationRepository;
    private final GoogleRoutesService googleRoutesService;
    private final TripNotificationsService notificationsService;
    private final LocationService locationService;

    @Override
    public TransportationDto createTransportation(@NotNull Long tripId, @Valid TransportationCreateDto transportationCreateDto)
        throws AccessDeniedException, IllegalArgumentException, NotFoundException {
        LOGGER.trace("Creating transportation {}", transportationCreateDto);
        tripService.checkGeneralAccess(tripId);

        Transportation transportationToCreate = transportationMapper.transportationCreateDtoToEntity(transportationCreateDto);
        Trip trip = tripService.getTripEntityById(tripId);
        Location city = locationService.getLocationEntityById(transportationCreateDto.cityId());

        if (city.getType() != LocationType.CITY) {
            throw new IllegalArgumentException("Location with id " + transportationCreateDto.cityId() + " is not a city. ");
        }

        transportationToCreate.setCity(city);
        transportationToCreate.setTrip(trip);

        try {
            if (transportationCreateDto.transportationMode().supportsGoogleRoutes()) {
                populateRouteDataFromGoogleMaps(transportationToCreate, transportationCreateDto);
            }

            Transportation saved = transportationRepository.save(transportationToCreate);
            LOGGER.debug("Successfully created transportation with id {}", saved.getId());
            return transportationMapper.entityToTransportationDto(saved);

        } catch (Exception e) {
            LOGGER.error("Failed to create transportation for trip {}: {}", tripId, e.getMessage());
            throw new RuntimeException("Failed to create transportation", e);
        }
    }

    @Override
    public TransportationDto getTransportationDtoById(Long transportationId) throws NotFoundException, AccessDeniedException {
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

    @Override
    public void deleteTransportation(@NotNull Long transportationId) throws NotFoundException, AccessDeniedException {
        LOGGER.trace("Deleting transportation with id {}", transportationId);
        Optional<Transportation> optionalTransportation = transportationRepository.findById(transportationId);
        if (optionalTransportation.isPresent()) {
            Transportation transportation = optionalTransportation.get();
            tripService.checkGeneralAccess(transportation.getTrip().getId());
            transportationRepository.deleteById(transportationId);
            notificationsService.sendNotification(transportation.getId(),
                new TripNotification(TripNotificationType.DELETE, TripNotificationTarget.TRANSPORT));
        }
    }

    private void populateRouteDataFromGoogleMaps(Transportation transportation, TransportationCreateDto dto) {
        GoogleRoutesResponseDto routeResponse = googleRoutesService.getRoute(
            dto.startAddress(),
            dto.endAddress(),
            dto.transportationMode(),
            dto.avoidTolls(),
            dto.avoidHighways(),
            dto.avoidFerries(),
            dto.gasType()
        );

        transportation.setEncodedPolyline(googleRoutesService.getEncodedPolyline(routeResponse));
        transportation.setDurationSeconds(googleRoutesService.getDurationSeconds(routeResponse));
        transportation.setDistanceMeters(googleRoutesService.getDistanceMeters(routeResponse));

        setEstimatedCost(transportation, routeResponse, dto);
    }

    private void setEstimatedCost(Transportation transportation, GoogleRoutesResponseDto routeResponse, TransportationCreateDto dto) {
        if (dto.transportationMode() == TransportationMode.DRIVE && dto.fuelPrice() != null) {
            BigDecimal calculatedCost = googleRoutesService.calculateEstimatedCost(routeResponse, dto.fuelPrice());
            if (calculatedCost != null) {
                transportation.setEstimatedCost(calculatedCost);
                return;
            }
        }
        if (dto.estimatedCost() != null) {
            transportation.setEstimatedCost(dto.estimatedCost());
        }
    }

    @Override
    public NoteDto getNoteOfTransportation(Long id) throws NotFoundException, AccessDeniedException {
        LOGGER.trace("Getting note for transporation with id {}", id);
        Transportation transportation = getTransportationById(id);
        tripService.checkGeneralAccess(transportation.getTrip().getId());
        return transportationMapper.toNoteDtoFromTransportation(transportation);
    }

    @Override
    public NoteDto setNoteOfTransportation(Long id, NoteDto setNoteDto) throws AccessDeniedException, NotFoundException {
        LOGGER.trace("Setting note for location with id {}", id);
        Transportation transportation = getTransportationById(id);
        tripService.checkGeneralAccess(transportation.getTrip().getId());
        if (transportation.getNote() == null) {
            Note note = new Note();
            note.setTransportation(transportation);
            transportation.setNote(note);
        }
        transportation.getNote().setContent(setNoteDto.content());
        return transportationMapper.toNoteDtoFromTransportation(transportationRepository.save(transportation));
    }

    private Transportation getTransportationById(Long id) throws NotFoundException {
        return transportationRepository.findById(id).orElseThrow(() -> new NotFoundException("Could not find location with id " + id));
    }
}