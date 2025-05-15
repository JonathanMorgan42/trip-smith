package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.LocationCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.LocationDetailDto;
import jakarta.validation.Valid;

public interface LocationService {
    /**
     * Creates a new location.
     *
     * @param location the location to create
     * @return the created location with generated id
     */
    LocationDetailDto createLocation(@Valid LocationCreateDto location);
}
