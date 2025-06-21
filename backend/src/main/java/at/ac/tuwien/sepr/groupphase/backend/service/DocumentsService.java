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
    void saveTripDocument(@NotNull MultipartFile document, @NotNull Long tripId) throws IOException, AccessDeniedException, NotFoundException;

    void saveLocationDocument(@NotNull MultipartFile document, @NotNull Long tripId, @NotNull Long locationId)
        throws IOException, AccessDeniedException, NotFoundException;

    void saveTransportationDocument(@NotNull MultipartFile document, @NotNull Long tripId, @NotNull Long locationId)
        throws IOException, AccessDeniedException, NotFoundException;

    Resource getTripDocumentByName(@NotNull Long tripId, @NotBlank String fileName) throws IOException, AccessDeniedException, NotFoundException;

    Resource getLocationDocumentByName(@NotNull Long tripId, @NotNull Long locationId, @NotBlank String fileName)
        throws IOException, AccessDeniedException, NotFoundException;

    Resource getTransportationDocumentByName(@NotNull Long tripId, @NotNull Long locationId, @NotBlank String fileName)
        throws IOException, AccessDeniedException, NotFoundException;

    void deleteTripDocumentByName(@NotNull Long tripId, @NotBlank String filename) throws IOException, AccessDeniedException, NotFoundException;

    void deleteLocationDocumentByName(@NotNull Long tripId, @NotNull Long locationId, @NotBlank String filename)
        throws IOException, AccessDeniedException, NotFoundException;

    void deleteTransportationDocumentByName(@NotNull Long tripId, @NotNull Long locationId, @NotBlank String filename)
        throws IOException, AccessDeniedException, NotFoundException;

    List<String> listTripDocuments(@NotNull Long tripId) throws AccessDeniedException, NotFoundException;

    List<String> listLocationDocuments(@NotNull Long tripId, @NotNull Long locationId) throws AccessDeniedException, NotFoundException;

    List<String> listTransportationDocuments(@NotNull Long tripId, @NotNull Long locationId) throws AccessDeniedException, NotFoundException;

    void moveLocationDocuments(@NotNull Long tripId, @NotNull Long locationId, @NotNull Long tripDocumentId) throws AccessDeniedException, IOException;
}
