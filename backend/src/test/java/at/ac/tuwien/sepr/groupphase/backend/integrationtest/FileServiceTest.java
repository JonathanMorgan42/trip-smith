package at.ac.tuwien.sepr.groupphase.backend.integrationtest;

import at.ac.tuwien.sepr.groupphase.backend.repository.impl.FileSystemDocumentRepository;
import jakarta.validation.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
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

    private FileSystemDocumentRepository storageService;

    @BeforeEach
    void setUp() throws IOException {
        storageService = new FileSystemDocumentRepository(tempRoot);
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
        Path expectedDir = tempRoot.resolve("trips").resolve(String.valueOf(tripId));
        storageService.saveFile(multipartFile, expectedDir.toString());

        // then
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
        storageService.saveFile(multipartFile, "trips/" + tripId + "/locations/" + locationId + "/");

        // then
        Path expectedDir = tempRoot.resolve("trips").resolve(String.valueOf(tripId)).resolve("locations").resolve(String.valueOf(locationId));
        Path savedFile = expectedDir.resolve(StringUtils.cleanPath(originalFilename));
        assertTrue(Files.exists(savedFile), "File should exist on disk");

        byte[] savedBytes = Files.readAllBytes(savedFile);
        assertArrayEquals(content, savedBytes, "File content should match input");
    }
}
