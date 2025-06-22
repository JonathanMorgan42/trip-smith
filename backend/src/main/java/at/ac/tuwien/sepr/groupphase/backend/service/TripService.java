package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.note.NoteDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.trip.TripCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.trip.TripDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.trip.TripInviteTokenDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.trip.TripUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.user.UserInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Trip;
import at.ac.tuwien.sepr.groupphase.backend.exception.InvalidInviteTokenException;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.OwnerCannotLeaveException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;


public interface TripService {
    /**
     * Creates a new trip.
     *
     * @param trip the trip to create
     * @return the created trip with generated ID
     */
    TripDetailDto createTrip(@Valid TripCreateDto trip);

    /**
     * Retrieves a tripDetailDto by its ID.
     *
     * @param id the ID of the trip to retrieve
     * @return the trip with the given ID
     * @throws NotFoundException     if trip is not found
     * @throws AccessDeniedException if the user does not have general access to the trip
     */
    TripDetailDto getTripById(@NotNull Long id) throws NotFoundException, AccessDeniedException;

    /**
     * Retrieves a Trip-Entity by its ID.
     * This should method also provides general access tests for the trip,
     * so that the trip is only delivered if the calling user has general access.
     *
     * @param id the ID of the trip to retrieve
     * @return the trip with given ID
     * @throws NotFoundException     if trip is not found
     * @throws AccessDeniedException if the user does not have general access to the trip
     */
    Trip getTripEntityById(@NotNull Long id) throws NotFoundException, AccessDeniedException;

    /**
     * Updates the trip specified by the given DTO
     * with the data contained in the DTO.
     *
     * @param updateDto Update-data about the trip
     * @return the details of the trip with updated data
     * @throws AccessDeniedException If the user updating the trip is not the owner
     * @throws NotFoundException     If the trip is not found
     */
    TripDetailDto updateTrip(@Valid TripUpdateDto updateDto) throws AccessDeniedException, NotFoundException;

    /**
     * Gets the trips for the current user.
     *
     * @return list of TripDetailDto
     */
    List<TripDetailDto> getTripsForUser();

    /**
     * Delete the trip specified by the given id.
     *
     * @throws AccessDeniedException If the user deleting the trip is not the owner
     * @throws NotFoundException     If the trip is not found
     */
    void deleteTrip(Long id) throws NotFoundException, AccessDeniedException;

    /**
     * Gets a note from a trip with the given id.
     *
     * @param id ID of the trip for which the note should be retrieved
     * @return NoteDto, containing the content of the note
     * @throws NotFoundException     If trip with given id is not found
     * @throws AccessDeniedException If the user is not allowed to access the trip
     */
    NoteDto getNoteOfTrip(@NotNull Long id) throws NotFoundException, AccessDeniedException;

    /**
     * Sets a note in the database for a trip from a NoteDto.
     *
     * @param id         The id of the trip for which the note should be set
     * @param setNoteDto The input-data used to set the note
     * @return NoteDto that contains the information about the newly created note
     * @throws AccessDeniedException If the user is not allowed to create the note
     * @throws NotFoundException     If trip with given id is not found
     */
    NoteDto setNoteForTrip(@NotNull Long id, @Valid NoteDto setNoteDto) throws AccessDeniedException, NotFoundException;

    /**
     * Checks whether the current user has general access to the trip with the given tripId.
     *
     * @param tripId ID of the trip for which to check access
     * @throws NotFoundException     If there is no trip with the given tripId
     * @throws AccessDeniedException If the user does not have general access to the trip
     */
    void checkGeneralAccess(Long tripId) throws NotFoundException, AccessDeniedException;

    /**
     * Creates an invite-token for the trip with the given id.
     * If there already exists an invite-token for the trip, the old token is invalidated and replaced by the new one.
     *
     * @param id ID of the trip for which the token should be retrieved
     * @return the token of the trip
     * @throws AccessDeniedException If the user is not the owner of the trip
     * @throws NotFoundException     If trip with given id is not found
     */
    TripInviteTokenDto createInviteToken(@NotNull Long id) throws NotFoundException, AccessDeniedException;

    /**
     * Gets the invite-token for the trip with the given id.
     *
     * @param id ID of the trip for which the token should be retrieved
     * @return the token of the trip
     * @throws AccessDeniedException If the user is not the owner of the trip
     * @throws NotFoundException     If trip with given id is not found or there is no invite token for the trip
     */
    TripInviteTokenDto getInviteToken(@NotNull Long id) throws NotFoundException, AccessDeniedException;

    /**
     * Processes the input of an inviteToken, by adding the user to the related trip.
     * After successfully adding the user to the trip, the id of the trip is returned.
     * If the user is already part of the trip, the id is returned too.
     *
     * @param inviteToken token of the trip to associate the user with
     * @return the id of the trip, if the user is part of the trip associated with the token after this method
     * @throws InvalidInviteTokenException if the processing of the token does not lead to an associated trip
     */
    Long processInviteToken(String inviteToken) throws InvalidInviteTokenException;

    /**
     * Returns the participants of the trip with the given id as UserInfoDtos.
     *
     * @param id ID of the trip for which the participants should be retrieved
     * @return List of UserInfoDtos of the participants
     * @throws NotFoundException     if the trip with the given id does not exist
     * @throws AccessDeniedException if the user has no general access to the trip
     */
    List<UserInfoDto> getTripParticipants(@NotNull Long id) throws NotFoundException, AccessDeniedException;

    /**
     * Removes the user with the userId from the trip with tripId if the user is participant.
     * Ensures that the user is not in the participants of the trip afterward.
     *
     * @param tripId ID of the trip
     * @param userId ID of the user to remove
     * @throws NotFoundException     If the trip was not found
     * @throws AccessDeniedException If the user is not owner of the trip
     */
    void deleteTripParticipant(@NotNull Long tripId, @NotNull Long userId) throws NotFoundException, AccessDeniedException;

    /**
     * Removes the current user as a participant of the trip with the given id.
     * Ensures that the user is not participant of the trip afterward.
     * This does not throw AccessDeniedException if user does not have access to trip,
     * since this indicates that the user is not a participant of the trip.
     *
     * @param id ID of the trip from which to remove the user from
     * @throws NotFoundException         If the trip with the given id is not found
     * @throws OwnerCannotLeaveException If the owner tries to leave the trip
     */
    void leaveTripAsParticipant(@NotNull Long id) throws NotFoundException, OwnerCannotLeaveException;
}
