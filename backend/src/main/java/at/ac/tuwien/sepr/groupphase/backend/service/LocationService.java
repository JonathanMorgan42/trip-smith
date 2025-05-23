package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.location.LocationCountryDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.location.LocationCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.location.LocationDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.location.LocationUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.note.NoteDto;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;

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
     * Gets a note from a location with the given id.
     *
     * @param id ID of the location for which the note should be retrieved
     * @return NoteDto, containing the content of the note
     * @throws NotFoundException     If location with given id is not found
     * @throws AccessDeniedException If the user is not allowed to access the location
     */
    NoteDto getNoteOfLocation(@NotNull Long id) throws NotFoundException, AccessDeniedException;

    /**
     * Sets a note in the database for a location from a NoteDto.
     *
     * @param id         The id of the location for which the note should be set
     * @param setNoteDto The input-data used to set the note
     * @return NoteDto that contains the information about the newly created note
     * @throws AccessDeniedException If the user is not allowed to create the note
     * @throws NotFoundException     If location with given id is not found
     */
    NoteDto setNoteOfLocation(@NotNull Long id, @Valid NoteDto setNoteDto) throws AccessDeniedException, NotFoundException;

    /**
     * Gets a list of whole location trees corresponding to the given trip id.
     *
     * @param tripId the given trip id
     * @return A list of LocationsCountryDtos that include all Locations and the grouping structure underneath.
     * @throws NotFoundException when the trip is not present
     */
    List<LocationCountryDto> getLocationsByTripId(@NotNull Long tripId) throws NotFoundException;

    /**
     * Deletes a location given by their id.
     *
     * @param id The id of the location to delete.
     * @throws NotFoundException               if the location with given id is not found
     * @throws DataIntegrityViolationException if the location type is not of PLACE or CITY
     */
    void deleteLocation(@NotNull Long id) throws NotFoundException, DataIntegrityViolationException;

    /**
     * Updates a location given by their id.
     *
     * @param id                The id of the location to update
     * @param locationUpdateDto The updated data
     * @return the details of the updated location
     * @throws NotFoundException if the location with given id is not found
     */
    LocationDto updateLocation(@NotNull Long id, @Valid LocationUpdateDto locationUpdateDto) throws NotFoundException;
}
