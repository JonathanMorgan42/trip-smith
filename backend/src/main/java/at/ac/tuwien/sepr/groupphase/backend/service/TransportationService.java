package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.note.NoteDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.transportation.TransportationCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.transportation.TransportationDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.transportation.TransportationUpdateDto;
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
     *                                required fields: tripId, transportationMode, encodedPolyline,
     *                                startAddress, endAddress
     * @param tripId                  the trip that corresponds to the location
     * @return the created transportation with generated ID and any computed values such as estimated costs or route optimizations
     * @throws IllegalArgumentException if the transportationDto is null or contains invalid data
     * @throws AccessDeniedException    If the user is not allowed to create a Transportation
     * @throws NotFoundException        if the trip that the transportation belongs to does not exist
     */
    TransportationDto createTransportation(@NotNull Long tripId, @Valid TransportationCreateDto transportationCreateDto) throws AccessDeniedException, IllegalArgumentException, NotFoundException;


    /**
     * Retrieves a transportation entry by its unique identifier.
     *
     * @param transportationId the unique identifier of the transportation to retrieve. Must not be null
     * @return the transportation data transfer object containing all transportation details
     * @throws AccessDeniedException If the user is not allowed to access the transportation
     */
    TransportationDto getTransportationDtoById(@NotNull Long transportationId) throws NotFoundException, AccessDeniedException;

    /**
     * Retrieves all transportation entries associated with a specific trip.
     *
     * @param tripId the unique identifier of the trip. Must not be null
     * @return a list of transportation data transfer objects for the specified trip. Returns an empty list if no transportations exist for the trip
     * @throws NotFoundException     if the specified trip ID does not exist
     * @throws AccessDeniedException if the user does not have the rights to get the transportations
     */
    List<TransportationDto> getTransportationsByTripId(@NotNull Long tripId) throws NotFoundException, AccessDeniedException;


    /**
     * Updates an existing transportation entry with the provided data.
     *
     * @param transportationId the unique identifier of the transportation to be updated. Must not be null.
     * @param transportationUpdateDto the transportation update data that contains the new details.
     * @return TransportationDto to new transportation
     * @throws NotFoundException if the transportation with the specified ID does not exist.
     * @throws AccessDeniedException if the user does not have permission to update the specified transportation.
     */
    TransportationDto updateTransportation(@NotNull Long transportationId, @Valid TransportationUpdateDto transportationUpdateDto) throws NotFoundException, AccessDeniedException;

    /**
     * Removes the transportation with the given id from the system.
     *
     * @param transportationId ID of the transportation that should be removed
     * @throws NotFoundException     If the trip associated with the transportation does not exist.
     * @throws AccessDeniedException If the user has not the privileges to delete this transportation.
     */
    void deleteTransportation(@NotNull Long transportationId) throws NotFoundException, AccessDeniedException;

    /**
     * Gets a note from transportation with the given id.
     *
     * @param id ID of the transportation for which the note should be retrieved
     * @return NoteDto, containing the content of the note
     * @throws NotFoundException     If transportation with given id is not found
     * @throws AccessDeniedException If the user is not allowed to access the transportation
     */
    NoteDto getNoteOfTransportation(@NotNull Long id) throws NotFoundException, AccessDeniedException;

    /**
     * Sets a note in the database for transportation from a NoteDto.
     *
     * @param id         The id of the transportation for which the note should be set
     * @param setNoteDto The input-data used to set the note
     * @return NoteDto that contains the information about the newly created note
     * @throws AccessDeniedException If the user is not allowed to create the note
     * @throws NotFoundException     If transportation with given id is not found
     */
    NoteDto setNoteOfTransportation(@NotNull Long id, @Valid NoteDto setNoteDto) throws AccessDeniedException, NotFoundException;
}