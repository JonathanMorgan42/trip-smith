package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.LocationCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.LocationDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.DuplicateException;
import jakarta.validation.Valid;

public interface LocationService {
    /**
     * Creates a new location.
     *
     * @param location the location to create
     * @return the created location with generated id
     * @throws DuplicateException Throws a DuplicateException when the location already persists in the data store.
     */
    LocationDto createLocation(@Valid LocationCreateDto location) throws DuplicateException;
}
