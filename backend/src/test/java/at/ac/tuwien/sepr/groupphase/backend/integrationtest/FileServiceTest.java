package at.ac.tuwien.sepr.groupphase.backend.integrationtest;

import at.ac.tuwien.sepr.groupphase.backend.repository.impl.FileSystemDocumentRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.DocumentServiceImpl;
import jakarta.validation.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ActiveProfiles({"test"})
public class FileServiceTest {
    @TempDir
    Path tempRoot;

    private DocumentServiceImpl storageService;

    @BeforeEach
    void setUp() throws IOException {
        storageService = new DocumentServiceImpl(new FileSystemDocumentRepository(tempRoot));
    }

    @Test
    void saveDocument_success() throws Exception {
        // given
        String originalFilename = "test.txt";
        byte[] content = "Hello, Spring!".getBytes();
        MultipartFile multipartFile = new MockMultipartFile(
            "document",
            originalFilename,
            "text/plain",
            content
        );

        Long tripId = 42L;

        // when
        storageService.saveTripDocument(multipartFile, tripId);

        // then
        Path expectedDir = tempRoot.resolve("trips").resolve(String.valueOf(tripId));
        Path savedFile = expectedDir.resolve(StringUtils.cleanPath(originalFilename));
        assertTrue(Files.exists(savedFile), "File should exist on disk");

        byte[] savedBytes = Files.readAllBytes(savedFile);
        assertArrayEquals(content, savedBytes, "File content should match input");
    }

    @Test
    void saveDocumentForLocation_success() throws Exception {
        // given
        String originalFilename = "test.txt";
        byte[] content = """
            A piece of green pepper
              fell
            off the wooden salad bowl:
              so what? ~ Richard Brautigan""".getBytes();
        MultipartFile multipartFile = new MockMultipartFile(
            "document",
            originalFilename,
            "text/plain",
            content
        );

        Long tripId = 42L;
        Long locationId = 420L;

        // when
        storageService.saveLocationDocument(multipartFile, tripId, locationId);

        // then
        Path expectedDir = tempRoot.resolve("trips").resolve(String.valueOf(tripId)).resolve("locations").resolve(String.valueOf(locationId));
        Path savedFile = expectedDir.resolve(StringUtils.cleanPath(originalFilename));
        assertTrue(Files.exists(savedFile), "File should exist on disk");

        byte[] savedBytes = Files.readAllBytes(savedFile);
        assertArrayEquals(content, savedBytes, "File content should match input");
    }

    @Test
    void saveDocument_emptyFile_throwsValidationException() {
        // given an empty multipart file
        MultipartFile emptyFile = new MockMultipartFile(
            "document",
            "empty.txt",
            "text/plain",
            new byte[0]
        );

        // when / then
        ValidationException ex = assertThrows(
            ValidationException.class,
            () -> storageService.saveTripDocument(emptyFile, 1L),
            "Expected ValidationException for empty file"
        );
        assertEquals("File is empty", ex.getMessage());
    }

    @Test
    void saveDocument_blankFileName_throwsValidationException() {
        // given an empty multipart file
        byte[] content = "Hello, Spring!".getBytes();

        MultipartFile emptyFile = new MockMultipartFile(
            "document",
            "",
            "text/plain",
            content
        );

        // when / then
        ValidationException ex = assertThrows(
            ValidationException.class,
            () -> storageService.saveTripDocument(emptyFile, 1L),
            "Expected ValidationException for empty file"
        );
        assertEquals("File name is empty", ex.getMessage());
    }

    @Test
    void saveDocument_noFileName_throwsValidationException() {
        // given an empty multipart file
        byte[] content = "Hello, Spring!".getBytes();

        MultipartFile emptyFile = new MockMultipartFile(
            "document",
            null,
            "text/plain",
            content
        );

        // when / then
        ValidationException ex = assertThrows(
            ValidationException.class,
            () -> storageService.saveTripDocument(emptyFile, 1L),
            "Expected ValidationException for empty file"
        );
        assertEquals("File name is empty", ex.getMessage());
    }
}
