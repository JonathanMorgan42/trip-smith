package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.LocationCountryDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.LocationCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.LocationDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;

public interface LocationService {
    /**
     * Creates a new location.
     *
     * @param tripId   the trip that corresponds to the location
     * @param location the location to create
     * @return the created location with generated id
     * @throws DataIntegrityViolationException when the location already persists in the data store.
     */
    LocationDto createLocation(@NotNull Long tripId, @Valid LocationCreateDto location) throws DataIntegrityViolationException;

    /**
     * Gets a list of whole location trees corresponding to the given trip id.
     *
     * @param tripId the given trip id
     * @return A list of LocationsCountryDtos that include all Locations and the grouping structure underneath.
     * @throws NotFoundException when the trip is not present
     */
    List<LocationCountryDto> getLocationsByTripId(@NotNull Long tripId) throws NotFoundException;
}
