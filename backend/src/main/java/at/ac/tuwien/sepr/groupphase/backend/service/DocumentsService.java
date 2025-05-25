package at.ac.tuwien.sepr.groupphase.backend.service;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Collection;
import java.util.List;

public interface DocumentsService {
    void saveTripDocument(@NotNull MultipartFile document, @NotNull Long tripId) throws IOException;

    void saveLocationDocument(@NotNull MultipartFile document, @NotNull Long tripId, @NotNull Long locationId) throws IOException;

    Resource getTripDocumentByName(@NotNull Long tripId, @NotBlank String fileName) throws IOException;

    Resource getLocationDocumentByName(@NotNull Long tripId, @NotNull Long locationId, @NotBlank String fileName) throws IOException;

    void deleteTripDocumentByName(@NotNull Long tripId, @NotBlank String filename) throws IOException;

    void deleteLocationDocumentByName(@NotNull Long tripId, @NotNull Long locationId, @NotBlank String filename) throws IOException;

    List<String> listTripDocuments(@NotNull Long tripId);

    List<String> listLocationDocuments(@NotNull Long tripId, @NotNull Long locationId);
}
