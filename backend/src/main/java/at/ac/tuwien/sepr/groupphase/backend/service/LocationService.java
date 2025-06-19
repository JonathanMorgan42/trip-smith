package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.location.LocationCountryDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.location.LocationCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.location.LocationDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.location.LocationUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.note.NoteDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Location;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;

public interface LocationService {
    /**
     * Creates a new location and groups them to a corresponding parent location
     * or if no parent exists and a parent was given that parent will be created automatically.
     * This behaviour will cascade upwards.
     * <br>
     * <br>
     * When creating a new location with given parent, 3 scenarios can occur.
     * In every scenario only the parent location will be saved and because of 'CascadeType.ALL' the children will be saved automatically.
     * If a location has no given parent, it will still be saved.
     * <ul>
     * <li> New location with no pre-existing possible parents. The parent locations and the original will be created within the persistent data store. </li>
     * <li> New location with pre-existing parents, where the date matches up perfectly. The location will be grouped to that parent. </li>
     * <li> New location with pre-existing parents, where the dates only overlap. Then the new location will be grouped to that parent and the parent's date
     *  will be updated automatically so that the new location will fit inside it. This behaviour will also cascade upwards. </li>
     * </ul>
     *
     * @param tripId   the trip that corresponds to the location
     * @param location the location to create
     * @return the created location
     * @throws AccessDeniedException if the user does not have the rights to add location to the trip
     */
    LocationDto createLocation(@NotNull Long tripId, @Valid LocationCreateDto location) throws AccessDeniedException;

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
     * @throws NotFoundException     when the trip is not present
     * @throws AccessDeniedException if the user does not have the rights to get the locations
     */
    List<LocationCountryDto> getLocationsByTripId(@NotNull Long tripId) throws NotFoundException, AccessDeniedException;


    /**
     * Gets a location entity by id for internal service use.
     *
     * @param id the location id
     * @return the location entity
     * @throws NotFoundException if location not found
     * @throws AccessDeniedException if user doesn't have access
     */
    Location getLocationEntityById(@NotNull Long id) throws NotFoundException, AccessDeniedException;


    /**
     * Deletes a location given by their id.
     *
     * @param id The id of the location to delete.
     * @throws NotFoundException     if the location with given id is not found
     * @throws AccessDeniedException if the user does not have the rights to delete this location
     */
    void deleteLocation(@NotNull Long id) throws NotFoundException, AccessDeniedException;

    /**
     * Updates a location given by their id.
     *
     * @param id                The id of the location to update
     * @param locationUpdateDto The updated data
     * @return the details of the updated location
     * @throws NotFoundException     if the location with given id is not found
     * @throws AccessDeniedException if the user does not have the rights to update this location
     */
    LocationDto updateLocation(@NotNull Long id, @Valid LocationUpdateDto locationUpdateDto)
        throws NotFoundException, AccessDeniedException;
}
