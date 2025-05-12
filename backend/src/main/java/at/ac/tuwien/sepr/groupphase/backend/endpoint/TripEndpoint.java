package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TripCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TripDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TripUpdateRestDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import at.ac.tuwien.sepr.groupphase.backend.mapper.TripMapper;
import at.ac.tuwien.sepr.groupphase.backend.entity.Trip;
import at.ac.tuwien.sepr.groupphase.backend.service.TripService;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import jakarta.validation.Valid;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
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
public class TripEndpoint {
    private static final org.slf4j.Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final TripService tripService;
    private final TripMapper tripMapper;
    private final UserService userService;

    @Autowired
    public TripEndpoint(TripService tripService, TripMapper tripMapper, UserService userService) {
        this.tripService = tripService;
        this.tripMapper = tripMapper;
        this.userService = userService;
    }

    @PostMapping()
    @ResponseStatus(HttpStatus.CREATED)
    @Secured("ROLE_USER")
    public TripDetailDto createTrip(@Valid @RequestBody TripCreateDto tripCreateDto) {
        LOGGER.info("POST /api/v1/trips/ Creating trip with {}", tripCreateDto);
        LOGGER.info("New trip {}", tripCreateDto);
        LOGGER.trace("New trip {}", tripCreateDto);

        return tripService.createTrip(tripCreateDto);
    }

    @GetMapping("/my-trips")
    @Secured("ROLE_USER")
    public List<TripDetailDto> getTripsByUser() {
        User owner = userService.getCurrentUser();
        LOGGER.info("GET /api/v1/trips/list Getting trips for user {}", owner.getId());
        LOGGER.trace("Getting trips for current user with id {}", owner.getId());
        return tripService.getTripsForUser(owner);
    }

    @GetMapping("/{id}")
    @Secured("ROLE_USER")
    public TripDetailDto getTrip(@PathVariable("id") Long id) {
        LOGGER.info("GET /api/v1/trips/{} Getting trip with {}", id, id);
        LOGGER.info("Getting trip with id {}", id);
        LOGGER.trace("Getting trip with id {}", id);
        return tripService.getTripById(id);
    }

    @PutMapping("/{id}")
    @Secured("ROLE_USER")
    public TripDetailDto updateTrip(@PathVariable("id") Long id, @Valid @RequestBody TripUpdateRestDto tripUpdateRestDto)
        throws AccessDeniedException, NotFoundException, ValidationException {
        LOGGER.info("PUT /api/v1/trips/{} Updating trip with {}", id, id);
        LOGGER.info("New data of the trip {}", tripUpdateRestDto);
        LOGGER.trace("New data of the trip {}", tripUpdateRestDto);

        return tripService.updateTrip(tripMapper.tripUpdateRestDtoToTripUpdateDto(tripUpdateRestDto, id));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Secured("ROLE_USER")
    public void deleteTrip(@PathVariable("id") Long id) throws NotFoundException {
        LOGGER.info("DELETE /api/v1/trips/{} Deleting trip with id {}", id, id);
        LOGGER.trace("Deleting trip with id {}", id);
        tripService.deleteTrip(id);
    }
}
