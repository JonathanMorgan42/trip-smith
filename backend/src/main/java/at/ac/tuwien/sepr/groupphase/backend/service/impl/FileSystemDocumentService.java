package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.service.DocumentsService;
import jakarta.validation.ValidationException;
import org.apache.commons.lang3.NotImplementedException;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Service
public class FileSystemDocumentService implements DocumentsService {
    private final Path rootLocation;

    public FileSystemDocumentService() throws IOException {
        this.rootLocation = Paths.get("documents");
        Files.createDirectories(rootLocation);
    }

    // used for testing to inject a temporaryDirectory that gets cleaned up by JUnit
    public FileSystemDocumentService(Path rootLocation) {
        this.rootLocation = rootLocation;
    }

    private void saveFile(MultipartFile document, Path folderPath) throws IOException, ValidationException {
        if (document.isEmpty()) {
            throw new ValidationException("File is empty");
        }

        String fileName = document.getOriginalFilename();

        if (fileName == null || fileName.isBlank()) {
            throw new ValidationException("File name is empty");
        }

        String filename = StringUtils.cleanPath(fileName);

        Path destinationFile = folderPath.resolve(filename).normalize();
        Files.createDirectories(folderPath);

        try (InputStream in = document.getInputStream()) {
            Files.copy(in, destinationFile, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    @Override
    public void saveDocument(MultipartFile document, Long tripId) throws ValidationException, IOException {
        saveFile(document, rootLocation.resolve(String.valueOf(tripId)));
    }

    @Override
    public void saveDocument(MultipartFile document, Long tripId, Long locationId) throws IOException, ValidationException {
        saveFile(document, rootLocation.resolve(String.valueOf(tripId)).resolve("locations").resolve(String.valueOf(locationId)));
    }

    @Override
    public MultipartFile getDocumentByName(Long tripId, String fileName) {
        throw new NotImplementedException();
    }

    @Override
    public MultipartFile getDocumentByName(Long tripId, Long locationId, String fileName) {
        throw new NotImplementedException();
    }

    @Override
    public void deleteDocumentByName(Long tripId, String filename) {
        throw new NotImplementedException();
    }

    @Override
    public void deleteDocumentByName(Long tripId, Long locationId, String filename) {
        throw new NotImplementedException();
    }
}
