package at.ac.tuwien.sepr.groupphase.backend.service;

import jakarta.xml.bind.ValidationException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface DocumentsService {
    void saveDocument(MultipartFile document, int trip) throws ValidationException, IOException;

    void saveDocument(MultipartFile document, int trip, int locationId);

    MultipartFile getDocumentByName(int tripId, String fileName);

    MultipartFile getDocumentByName(int tripId, int locationId, String fileName);

    void deleteDocumentByName(int tripId, String filename);

    void deleteDocumentByName(int tripId, int locationId, String filename);
}
