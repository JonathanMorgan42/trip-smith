package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.location.LocationCountryDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.location.LocationCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.location.LocationDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.note.NoteDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.transportation.TransportationCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.transportation.TransportationDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.trip.TripCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.trip.TripDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.trip.TripInviteTokenDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.trip.TripUpdateRestDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.user.UserInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.InvalidInviteTokenException;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.mapper.TripMapper;
import at.ac.tuwien.sepr.groupphase.backend.service.LocationService;
import at.ac.tuwien.sepr.groupphase.backend.service.TransportationService;
import at.ac.tuwien.sepr.groupphase.backend.service.TripService;
import jakarta.validation.Valid;
import jakarta.validation.ValidationException;
import lombok.RequiredArgsConstructor;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.lang.invoke.MethodHandles;
import java.util.List;

@RestController
@RequestMapping("/api/v1/trips")
@Secured("ROLE_USER")
@RequiredArgsConstructor
public class TripEndpoint {
    private static final org.slf4j.Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final TripService tripService;
    private final LocationService locationService;
    private final TripMapper tripMapper;
    private final TransportationService transportationService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Secured("ROLE_USER")
    public TripDetailDto createTrip(@RequestBody @Valid TripCreateDto tripCreateDto) {
        LOGGER.info("POST /api/v1/trips/ Creating trip with {}", tripCreateDto);
        return tripService.createTrip(tripCreateDto);
    }

    @GetMapping("/my-trips")
    @Secured("ROLE_USER")
    public List<TripDetailDto> getTripsByUser() {
        LOGGER.info("GET /api/v1/trips/list Getting trips for currently logged in user");
        return tripService.getTripsForUser();
    }

    @GetMapping("/{id}")
    @Secured("ROLE_USER")
    public TripDetailDto getTrip(@PathVariable("id") Long id) {
        LOGGER.info("GET /api/v1/trips/{} Getting trip with {}", id, id);
        return tripService.getTripById(id);
    }

    @PutMapping("/{id}")
    @Secured("ROLE_USER")
    public TripDetailDto updateTrip(@PathVariable("id") Long id, @RequestBody TripUpdateRestDto tripUpdateRestDto)
        throws AccessDeniedException, NotFoundException, ValidationException {
        LOGGER.info("PUT /api/v1/trips/{} Updating trip with {}", id, id);
        return tripService.updateTrip(tripMapper.tripUpdateRestDtoToTripUpdateDto(tripUpdateRestDto, id));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Secured("ROLE_USER")
    public void deleteTrip(@PathVariable("id") Long id) {
        LOGGER.info("DELETE /api/v1/trips/{} Deleting trip with id {}", id, id);
        try {
            tripService.deleteTrip(id);
        } catch (NotFoundException e) {
            LOGGER.info("Trip with id {} not found", id);
        }
    }

    @GetMapping("/{id}/note")
    @Secured("ROLE_USER")
    @ResponseStatus(HttpStatus.OK)
    public NoteDto getNoteOfTrip(@PathVariable("id") Long id) {
        LOGGER.info("GET /api/v1/trips/{}/note Getting note of trip with id {}", id, id);
        return tripService.getNoteOfTrip(id);
    }

    @PutMapping("/{id}/note")
    @Secured("ROLE_USER")
    @ResponseStatus(HttpStatus.OK)
    public NoteDto setNoteForTrip(@PathVariable("id") Long id, @RequestBody NoteDto setNoteDto) {
        LOGGER.info("PUT /api/v1/trips/{}/note Creating note for trip {} with following content: {}", id, id, setNoteDto);
        return tripService.setNoteForTrip(id, setNoteDto);
    }

    @GetMapping("/{id}/locations")
    @ResponseStatus(HttpStatus.OK)
    @Secured("ROLE_USER")
    public List<LocationCountryDto> getLocationsByTripId(@PathVariable("id") Long id) {
        LOGGER.info("GET /api/v1/trips/{}/locations", id);
        return locationService.getLocationsByTripId(id);

    }

    @PostMapping("/{id}/locations")
    @ResponseStatus(HttpStatus.CREATED)
    @Secured("ROLE_USER")
    public LocationDto createLocation(@PathVariable("id") Long id, @RequestBody LocationCreateDto locationCreateDto) {
        LOGGER.info("POST /api/v1/trips/{}/locations Creating location with {}", id, locationCreateDto);
        return locationService.createLocation(id, locationCreateDto);
    }

    @PostMapping("/{id}/transportations")
    @ResponseStatus(HttpStatus.CREATED)
    @Secured("ROLE_USER")
    public TransportationDto createTransportation(@PathVariable("id") Long id, @RequestBody @Valid TransportationCreateDto transportationCreateDto) {
        LOGGER.info("POST /api/v1/trips/{}/transportation Creating transportation with {}", id, transportationCreateDto);
        return transportationService.createTransportation(id, transportationCreateDto);
    }

    @PostMapping("{id}/token")
    @ResponseStatus(HttpStatus.OK)
    @Secured("ROLE_USER")
    public TripInviteTokenDto createInviteToken(@PathVariable("id") Long id) {
        LOGGER.info("POST /api/v1/trips/{}/createInviteToken Creating invite-token for trip {}", id, id);
        return tripService.createInviteToken(id);
    }

    @GetMapping("{id}/token")
    @ResponseStatus(HttpStatus.OK)
    @Secured("ROLE_USER")
    public TripInviteTokenDto getInviteToken(@PathVariable("id") Long id) throws AccessDeniedException, NotFoundException {
        LOGGER.info("GET /api/v1/trips/{}/getInviteToken Getting invite-token for trip {}", id, id);
        return tripService.getInviteToken(id);
    }

    @PostMapping("invite/{inviteToken}")
    @ResponseStatus(HttpStatus.OK)
    @Secured("ROLE_USER")
    public Long processInviteToken(@PathVariable("inviteToken") String inviteToken) throws InvalidInviteTokenException {
        LOGGER.info("POST /api/v1/trips/invite/{} Processing invite token to join trip", inviteToken);
        return tripService.processInviteToken(inviteToken);
    }

    @GetMapping("{id}/participants")
    @ResponseStatus(HttpStatus.OK)
    @Secured("ROLE_USER")
    public List<UserInfoDto> getParticipants(@PathVariable("id") Long id) {
        LOGGER.info("GET /api/v1/trips/{}/participants Getting participants of trip {}", id, id);
        return tripService.getTripParticipants(id);
    }
    
    @DeleteMapping("{tripId}/participants/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Secured("ROLE_USER")
    public void deleteParticipantFromTrip(@PathVariable("userId") Long userId, @PathVariable("tripId") Long tripId) {
        LOGGER.info("DELETE /api/v1/trips/{}/participants/{} Deleting participant with ID {} from trip {}", tripId, userId, userId, tripId);
        tripService.deleteTripParticipant(tripId, userId);
    }

    @DeleteMapping("{tripId}/participants")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Secured("ROLE_USER")
    public void leaveTripAsParticipant(@PathVariable("tripId") Long id) throws NotFoundException {
        LOGGER.info("DELETE /api/v1/trips/{}/participants Leaving trip with ID {} as participant", id, id);
        tripService.leaveTripAsParticipant(id);
    }

    @GetMapping("/{id}/transportations")
    @Secured("ROLE_USER")
    public List<TransportationDto> getTransportationsByTripId(@PathVariable("id") Long id) {
        LOGGER.info("GET /api/v1/trips/{}/transportations", id);
        return transportationService.getTransportationsByTripId(id);
    }
}