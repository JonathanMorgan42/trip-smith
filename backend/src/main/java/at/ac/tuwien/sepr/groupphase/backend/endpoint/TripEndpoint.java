package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.config.properties.SecurityProperties;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TripCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TripDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TripUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TripUpdateRestDto;
import at.ac.tuwien.sepr.groupphase.backend.mapper.TripMapper;
import at.ac.tuwien.sepr.groupphase.backend.entity.Trips;
import at.ac.tuwien.sepr.groupphase.backend.service.TripService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.nio.file.AccessDeniedException;

@RestController
@RequestMapping("/api/v1/trips")
public class TripEndpoint {

    private final TripService tripService;
    private final TripMapper tripMapper;

    @Autowired
    public TripEndpoint(TripService tripService, TripMapper tripMapper) {
        this.tripService = tripService;
        this.tripMapper = tripMapper;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Secured("ROLE_USER")
    public TripDetailDto createTrip(@Valid @RequestBody TripCreateDto tripCreateDto) {
        //TODO: Update to include owner on creation
        //TODO: Removing entites (in this layer DTOs should be used, Entities can be created in service)
        Trips trip = tripMapper.tripCreateDtoToEntity(tripCreateDto);
        Trips createdTrip = tripService.createTrip(trip);
        return tripMapper.entityToTripDetailDto(createdTrip);
    }

    @GetMapping("/{id}")
    @Secured("ROLE_USER")
    public TripDetailDto getTrip(@PathVariable("id") Long id) {
        Trips trip = tripService.getTripById(id);
        //TODO: Removing entites (in this layer DTOs should be used, Entities can be created in service)
        return tripMapper.entityToTripDetailDto(trip);
    }

    @PutMapping("/{id}")
    @Secured("ROLE_USER")
    public TripDetailDto updateTrip(@PathVariable Long id, @Valid @RequestBody TripUpdateRestDto tripUpdateRestDto) throws AccessDeniedException {
        return tripService.updateTrip(tripMapper.tripUpdateRestDtoToTripUpdateDto(tripUpdateRestDto, id));
    }
}
