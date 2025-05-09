package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TripCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TripDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper.TripMapper;
import at.ac.tuwien.sepr.groupphase.backend.entity.Trips;
import at.ac.tuwien.sepr.groupphase.backend.service.TripService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/trips")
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
    @PreAuthorize("isAuthenticated()")
    public TripDetailDto createTrip(@Valid @RequestBody TripCreateDto tripCreateDto) {
        Trips trip = tripMapper.tripCreateDtoToEntity(tripCreateDto);
        Trips createdTrip = tripService.createTrip(trip);
        return tripMapper.entityToTripDetailDto(createdTrip);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public TripDetailDto getTrip(@PathVariable("id") Long id) {
        Trips trip = tripService.getTripById(id);
        return tripMapper.entityToTripDetailDto(trip);
    }
}
