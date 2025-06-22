package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.core.io.Resource;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface DocumentsService {

    /**
     * Saves a document associated with a specific trip.
     *
     * @param document The multipart file representing the document to be saved. Must not be null.
     * @param tripId The ID of the trip to which the document belongs. Must not be null.
     * @throws IOException If an I/O error occurs during document storage.
     * @throws AccessDeniedException If the currently authenticated user does not have access to the trip.
     * @throws NotFoundException If the trip with the given ID is not found.
     */
    void saveTripDocument(@NotNull MultipartFile document, @NotNull Long tripId) throws IOException, AccessDeniedException, NotFoundException;

    /**
     * Saves a document associated with a specific location within a trip.
     *
     * @param document The multipart file representing the document to be saved. Must not be null.
     * @param tripId The ID of the trip to which the location and document belong. Must not be null.
     * @param locationId The ID of the location to which the document belongs. Must not be null.
     * @throws IOException If an I/O error occurs during document storage.
     * @throws AccessDeniedException If the currently authenticated user does not have access to the trip or location.
     * @throws NotFoundException If the trip or location with the given IDs is not found.
     */
    void saveLocationDocument(@NotNull MultipartFile document, @NotNull Long tripId, @NotNull Long locationId)
        throws IOException, AccessDeniedException, NotFoundException;


    /**
     * Saves a document associated with a specific transportation within a trip.
     *
     * @param document The multipart file representing the document to be saved. Must not be null.
     * @param tripId The ID of the trip to which the location and document belong. Must not be null.
     * @param transportationId The ID of the location to which the document belongs. Must not be null.
     * @throws IOException If an I/O error occurs during document storage.
     * @throws AccessDeniedException If the currently authenticated user does not have access to the trip or location.
     * @throws NotFoundException If the trip or location with the given IDs is not found.
     */
    void saveTransportationDocument(@NotNull MultipartFile document, @NotNull Long tripId, @NotNull Long transportationId)
        throws IOException, AccessDeniedException, NotFoundException;

    /**
     * Retrieves a trip document by its file name.
     *
     * @param tripId The ID of the trip to which the document belongs. Must not be null.
     * @param fileName The name of the document file to retrieve. Must not be blank.
     * @return A Spring {@link Resource} representing the requested document.
     * @throws IOException If an I/O error occurs during document retrieval.
     * @throws AccessDeniedException If the currently authenticated user does not have access to the trip.
     * @throws NotFoundException If the trip or the document with the given name is not found.
     */
    Resource getTripDocumentByName(@NotNull Long tripId, @NotBlank String fileName) throws IOException, AccessDeniedException, NotFoundException;

    /**
     * Retrieves a location document by its file name.
     *
     * @param tripId The ID of the trip to which the location and document belong. Must not be null.
     * @param locationId The ID of the location to which the document belongs. Must not be null.
     * @param fileName The name of the document file to retrieve. Must not be blank.
     * @return A Spring {@link Resource} representing the requested document.
     * @throws IOException If an I/O error occurs during document retrieval.
     * @throws AccessDeniedException If the currently authenticated user does not have access to the trip or location.
     * @throws NotFoundException If the trip, location, or the document with the given name is not found.
     */
    Resource getLocationDocumentByName(@NotNull Long tripId, @NotNull Long locationId, @NotBlank String fileName)
        throws IOException, AccessDeniedException, NotFoundException;

    /**
     * Retrieves a transportation document by its file name.
     *
     * @param tripId The ID of the trip to which the location and document belong. Must not be null.
     * @param transportationId The ID of the location to which the document belongs. Must not be null.
     * @param fileName The name of the document file to retrieve. Must not be blank.
     * @return A Spring {@link Resource} representing the requested document.
     * @throws IOException If an I/O error occurs during document retrieval.
     * @throws AccessDeniedException If the currently authenticated user does not have access to the trip or location.
     * @throws NotFoundException If the trip, location, or the document with the given name is not found.
     */
    Resource getTransportationDocumentByName(@NotNull Long tripId, @NotNull Long transportationId, @NotBlank String fileName)
        throws IOException, AccessDeniedException, NotFoundException;

    /**
     * Deletes a trip document by its file name.
     *
     * @param tripId The ID of the trip from which the document should be deleted. Must not be null.
     * @param filename The name of the document file to delete. Must not be blank.
     * @throws IOException If an I/O error occurs during document deletion.
     * @throws AccessDeniedException If the currently authenticated user does not have access to the trip.
     * @throws NotFoundException If the trip or the document with the given name is not found.
     */
    void deleteTripDocumentByName(@NotNull Long tripId, @NotBlank String filename) throws IOException, AccessDeniedException, NotFoundException;

    /**
     * Deletes a location document by its file name.
     *
     * @param tripId The ID of the trip to which the location and document belong. Must not be null.
     * @param locationId The ID of the location from which the document should be deleted. Must not be null.
     * @param filename The name of the document file to delete. Must not be blank.
     * @throws IOException If an I/O error occurs during document deletion.
     * @throws AccessDeniedException If the currently authenticated user does not have access to the trip or location.
     * @throws NotFoundException If the trip, location, or the document with the given name is not found.
     */
    void deleteLocationDocumentByName(@NotNull Long tripId, @NotNull Long locationId, @NotBlank String filename)
        throws IOException, AccessDeniedException, NotFoundException;

    /**
     * Deletes a transportation document by its file name.
     *
     * @param tripId The ID of the trip to which the location and document belong. Must not be null.
     * @param transportationId The ID of the location from which the document should be deleted. Must not be null.
     * @param filename The name of the document file to delete. Must not be blank.
     * @throws IOException If an I/O error occurs during document deletion.
     * @throws AccessDeniedException If the currently authenticated user does not have access to the trip or location.
     * @throws NotFoundException If the trip, location, or the document with the given name is not found.
     */
    void deleteTransportationDocumentByName(@NotNull Long tripId, @NotNull Long transportationId, @NotBlank String filename)
        throws IOException, AccessDeniedException, NotFoundException;

    /**
     * Lists all document file names associated with a specific trip.
     *
     * @param tripId The ID of the trip for which to list documents. Must not be null.
     * @return A list of strings, where each string is the name of a document file.
     * @throws AccessDeniedException If the currently authenticated user does not have access to the trip.
     * @throws NotFoundException If the trip with the given ID is not found.
     */
    List<String> listTripDocuments(@NotNull Long tripId) throws AccessDeniedException, NotFoundException;

    /**
     * Lists all document file names associated with a specific location within a trip.
     *
     * @param tripId The ID of the trip to which the location belongs. Must not be null.
     * @param locationId The ID of the location for which to list documents. Must not be null.
     * @return A list of strings, where each string is the name of a document file.
     * @throws AccessDeniedException If the currently authenticated user does not have access to the trip or location.
     * @throws NotFoundException If the trip or location with the given IDs is not found.
     */
    List<String> listLocationDocuments(@NotNull Long tripId, @NotNull Long locationId) throws AccessDeniedException, NotFoundException;

    /**
     * Lists all document file names associated with specific transportation within a trip.
     *
     * @param tripId The ID of the trip to which the location belongs. Must not be null.
     * @param transportationId The ID of the location for which to list documents. Must not be null.
     * @return A list of strings, where each string is the name of a document file.
     * @throws AccessDeniedException If the currently authenticated user does not have access to the trip or location.
     * @throws NotFoundException If the trip or location with the given IDs is not found.
     */
    List<String> listTransportationDocuments(@NotNull Long tripId, @NotNull Long transportationId) throws AccessDeniedException, NotFoundException;

    /**
     * Moves all documents from one location to another within the same trip.
     *
     * @param tripId The ID of the trip containing the locations. Must not be null.
     * @param fromLocationId The ID of the source location from which documents will be moved. Must not be null.
     * @param toLocationId The ID of the destination location to which documents will be moved. Must not be null.
     * @throws AccessDeniedException If the currently authenticated user does not have access to the trip or either location.
     * @throws IOException If an I/O error occurs during document movement.
     */
    void moveLocationDocuments(@NotNull Long tripId, @NotNull Long fromLocationId, @NotNull Long toLocationId) throws AccessDeniedException, IOException;
}
