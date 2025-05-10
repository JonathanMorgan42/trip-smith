package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TripDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TripUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Trips;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.nio.file.AccessDeniedException;
import java.util.Optional;

public interface TripService {
    /**
     * Creates a new trip.
     *
     * @param trip the trip to create
     * @return the created trip with generated ID
     * @throws IllegalArgumentException if trip is null or has invalid data
     */
    Trips createTrip(Trips trip);

    /**
     * Retrieves a trip by its ID.
     *
     * @param id the ID of the trip to retrieve
     * @return the trip with the given ID
     * @throws IllegalArgumentException if id is null
     */
    Trips getTripById(Long id);

    /**
     * Updates the trip specified by the given DTO
     * with the data contained in the DTO
     *
     * @param updateDto Update-data about the trip
     * @return the details of the trip with updated data
     */
    TripDetailDto updateTrip(TripUpdateDto updateDto) throws AccessDeniedException;
}
