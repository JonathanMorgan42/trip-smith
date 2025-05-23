package at.ac.tuwien.sepr.groupphase.backend.service;

import jakarta.validation.ValidationException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface DocumentsService {
    void saveDocument(MultipartFile document, Long trip) throws ValidationException, IOException;

    void saveDocument(MultipartFile document, Long tripId, Long locationId) throws IOException, ValidationException;

    MultipartFile getDocumentByName(Long tripId, String fileName);

    MultipartFile getDocumentByName(Long tripId, Long locationId, String fileName);

    void deleteDocumentByName(Long tripId, String filename);

    void deleteDocumentByName(Long tripId, Long locationId, String filename);
}
