package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.googleroutes.GoogleRoutesResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.note.NoteDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.transportation.TransportationCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.transportation.TransportationDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.transportation.TransportationUpdateDto;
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
        transportationToCreate.setNote(new Note());

        try {
            if (transportationCreateDto.transportationMode().supportsGoogleRoutes()) {
                populateRouteDataFromGoogleMaps(transportationToCreate);
            }

            Transportation saved = transportationRepository.save(transportationToCreate);
            LOGGER.debug("Successfully created transportation with id {}", saved.getId());
            notificationsService.sendNotification(tripId, new TripNotification(TripNotificationType.CREATE, TripNotificationTarget.TRANSPORT));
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
    public TransportationDto updateTransportation(@NotNull Long transportationId, @Valid TransportationUpdateDto transportationUpdateDto)
        throws AccessDeniedException, IllegalArgumentException, NotFoundException {
        LOGGER.trace("Updating transportation {}", transportationUpdateDto);
        Optional<Transportation> optionalTransportation = transportationRepository.findById(transportationId);
        optionalTransportation.orElseThrow(() -> new NotFoundException("Transportation not found with id: " + transportationId));
        Long tripId = optionalTransportation.get().getTrip().getId();
        tripService.checkGeneralAccess(tripId);

        Transportation transportationToUpdate = transportationMapper.transportationUpdateDtoToEntity(transportationUpdateDto);
        Trip trip = tripService.getTripEntityById(tripId);
        Location city = locationService.getLocationEntityById(transportationUpdateDto.cityId());

        if (city.getType() != LocationType.CITY) {
            throw new IllegalArgumentException("Location with id " + transportationUpdateDto.cityId() + " is not a city. ");
        }

        transportationToUpdate.setCity(city);
        transportationToUpdate.setTrip(trip);
        transportationToUpdate.setId(transportationId);

        try {
            if (transportationUpdateDto.transportationMode().supportsGoogleRoutes()) {
                populateRouteDataFromGoogleMaps(transportationToUpdate);
            }

            Transportation saved = transportationRepository.save(transportationToUpdate);
            LOGGER.debug("Successfully updated transportation with id {}", saved.getId());
            notificationsService.sendNotification(tripId, new TripNotification(TripNotificationType.UPDATE, TripNotificationTarget.TRANSPORT));

            return transportationMapper.entityToTransportationDto(saved);
        } catch (Exception e) {
            LOGGER.error("Failed to updated transportation for trip {}: {}", tripId, e.getMessage());
            throw new RuntimeException("Failed to create transportation", e);
        }
    }

    @Override
    public void deleteTransportation(@NotNull Long transportationId) throws NotFoundException, AccessDeniedException {
        LOGGER.trace("Deleting transportation with id {}", transportationId);
        Optional<Transportation> optionalTransportation = transportationRepository.findById(transportationId);
        if (optionalTransportation.isPresent()) {
            Long tripId = optionalTransportation.get().getTrip().getId();
            tripService.checkGeneralAccess(tripId);
            transportationRepository.deleteById(transportationId);
            notificationsService.sendNotification(tripId,
                new TripNotification(TripNotificationType.DELETE, TripNotificationTarget.TRANSPORT));
        }
    }

    private void populateRouteDataFromGoogleMaps(Transportation transportation) {
        GoogleRoutesResponseDto routeResponse = googleRoutesService.getRoute(
            transportation.getStartAddress(),
            transportation.getEndAddress(),
            transportation.getTransportationMode(),
            transportation.isAvoidTolls(),
            transportation.isAvoidHighways(),
            transportation.isAvoidFerries(),
            transportation.getGasType()
        );

        transportation.setEncodedPolyline(googleRoutesService.getEncodedPolyline(routeResponse));
        transportation.setDurationSeconds(googleRoutesService.getDurationSeconds(routeResponse));
        transportation.setDistanceMeters(googleRoutesService.getDistanceMeters(routeResponse));

        setEstimatedCost(transportation, routeResponse);
    }

    private void setEstimatedCost(Transportation transportation, GoogleRoutesResponseDto routeResponse) {
        if (transportation.getTransportationMode() == TransportationMode.DRIVE && transportation.getFuelPrice() != null) {
            BigDecimal calculatedCost = googleRoutesService.calculateEstimatedCost(routeResponse, transportation.getFuelPrice());
            if (calculatedCost != null) {
                transportation.setEstimatedCost(calculatedCost);
                return;
            }
        }
        if (transportation.getEstimatedCost() != null) {
            transportation.setEstimatedCost(transportation.getEstimatedCost());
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
            transportation.setNote(note);
        }
        transportation.getNote().setContent(setNoteDto.content());
        NoteDto result = transportationMapper.toNoteDtoFromTransportation(transportationRepository.save(transportation));
        notificationsService.sendNotification(transportation.getTrip().getId(), new TripNotification(TripNotificationType.UPDATE, TripNotificationTarget.TRANSPORT));
        return result;
    }

    private Transportation getTransportationById(Long id) throws NotFoundException {
        return transportationRepository.findById(id).orElseThrow(() -> new NotFoundException("Could not find location with id " + id));
    }
}