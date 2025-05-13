package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TripCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TripDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TripUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TripUpdateRestDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Trip;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;


public interface TripService {
    /**
     * Creates a new trip.
     *
     * @param trip the trip to create
     * @return the created trip with generated ID
     * @throws ValidationException if trip is null or has invalid data
     */
    TripDetailDto createTrip(TripCreateDto trip) throws ValidationException, AccessDeniedException;

    /**
     * Retrieves a trip by its ID.
     *
     * @param id the ID of the trip to retrieve
     * @return the trip with the given ID
     * @throws IllegalArgumentException if id is null
     * @throws NotFoundException if trip with given id is not found
     */
    TripDetailDto getTripById(Long id) throws IllegalArgumentException, NotFoundException;

    /**
     * Updates the trip specified by the given DTO
     * with the data contained in the DTO.
     *
     * @param updateDto Update-data about the trip
     * @return the details of the trip with updated data
     * @throws AccessDeniedException If the user updating the trip is not the owner
     * @throws NotFoundException If the trip is not found
     * @throws ValidationException If the updated data is invalid
     */
    TripDetailDto updateTrip(TripUpdateDto updateDto) throws AccessDeniedException, NotFoundException, ValidationException;

    List<TripDetailDto> getTripsForUser();

    void deleteTrip(Long id) throws NotFoundException, AccessDeniedException;
}
