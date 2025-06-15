package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.transportation.TransportationCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.transportation.TransportationDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;


public interface TransportationService {

    /**
     * Creates a new transportation entry and persists it to the database.
     * <br>
     * <br>
     * This method validates the provided transportation data, associates it with the specified trip,
     * and saves it as a new transportation record. The transportation must contain valid route
     * information including start and end addresses, transportation mode, and encoded polyline data.
     * Optional fields such as fuel price, gas type, and route preferences will be stored if provided.
     * <br>
     * <br>
     * The system will automatically calculate estimated costs based on distance, fuel consumption,
     * and current fuel prices if the transportation mode requires fuel.
     *
     * @param transportationCreateDto the transportation data to be created. Must not be null and contain
     *                         required fields: tripId, transportationMode, encodedPolyline,
     *                         startAddress, endAddress
     * @param tripId   the trip that corresponds to the location
     * @return the created transportation with generated ID and any computed values such as
     *         estimated costs or route optimizations
     * @throws IllegalArgumentException if the transportationDto is null or contains invalid data
     */
    TransportationDto createTransportation(@NotNull Long tripId, @Valid TransportationCreateDto transportationCreateDto) throws AccessDeniedException;

    /**
     * Retrieves a transportation entry by its unique identifier.
     * <br>
     * <br>
     * This method fetches a specific transportation record from the database using the provided
     * transportation ID. The returned transportation includes all route information, cost calculations,
     * and associated trip details.
     *
     * @param transportationId the unique identifier of the transportation to retrieve. Must not be null
     * @return the transportation with the specified ID, including all route and cost information
     * @throws NotFoundException if no transportation exists with the specified ID
     * @throws AccessDeniedException if the user does not have permission to access the transportation
     */
    TransportationDto getTransportationById(@NotNull Long transportationId)
        throws NotFoundException, AccessDeniedException;

    /**
     * Retrieves all transportation entries associated with a specific trip.
     * <br>
     * <br>
     * This method fetches all transportation records that belong to the specified trip ID.
     * The returned list includes all route information, cost calculations, and transportation
     * modes for each entry. If no transportation entries exist for the trip, an empty list is returned.
     *
     * @param tripId the unique identifier of the trip whose transportation entries should be retrieved. Must not be null
     * @return a list of all transportation entries for the specified trip, or an empty list if none exist
     * @throws NotFoundException if the specified trip ID does not exist
     * @throws AccessDeniedException if the user does not have permission to access the trip's transportation data
     */
    List<TransportationDto> getTransportationsByTripId(@NotNull Long tripId)
        throws NotFoundException, AccessDeniedException;
}