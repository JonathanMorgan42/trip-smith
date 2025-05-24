package at.ac.tuwien.sepr.groupphase.backend.integrationtest;

import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.repository.impl.FileSystemDocumentRepository;
import jakarta.validation.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.Resource;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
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

    @Test
    void deleteFile_success() throws IOException {
        // given
        String fileName = "to_delete.txt";
        Path fileToDelete = tempRoot.resolve(fileName);
        Files.createFile(fileToDelete);
        assertTrue(Files.exists(fileToDelete));

        // when
        storageService.deleteFile(fileName, tempRoot.toString());

        // then
        assertTrue(!Files.exists(fileToDelete));
    }

    @Test
    void listFiles_success() throws IOException {
        // given
        String dirPath = "test-dir";
        Path testDir = tempRoot.resolve(dirPath);
        Files.createDirectories(testDir);
        Files.createFile(testDir.resolve("file1.txt"));
        Files.createFile(testDir.resolve("file2.jpg"));
        Files.createDirectories(testDir.resolve("subdir")); // Create a sub directory, which should be ignored by listFiles

        // when
        Collection<String> files = storageService.listFiles(dirPath);

        // then
        assertEquals(2, files.size(), "Should find two files");
        assertTrue(files.contains("file1.txt"), "Should contain file1.txt");
        assertTrue(files.contains("file2.jpg"), "Should contain file2.jpg");
    }

    @Test
    void listFiles_nonExistentDirectory_throwsException() {
        // given
        String nonExistentDir = "non-existent-dir";

        // when + then
        assertThrows(ValidationException.class, () -> storageService.listFiles(nonExistentDir),
            "Should throw exception for non-existent directory");
    }

    @Test
    void listFiles_emptyDirectory_returnsEmptyCollection() throws IOException {
        // given
        String emptyDir = "empty-dir";
        Path emptyDirPath = tempRoot.resolve(emptyDir);
        Files.createDirectories(emptyDirPath);

        // when
        Collection<String> files = storageService.listFiles(emptyDir);

        // then
        assertTrue(files.isEmpty(), "Should return an empty collection for an empty directory");
    }

    @Test
    void readFile_success() throws IOException {
        // given
        String fileName = "read_this.txt";
        String content = "File content for reading";
        Path filePath = tempRoot.resolve(fileName);
        Files.write(filePath, content.getBytes());

        // when
        Resource resource = storageService.readFile(fileName, tempRoot.toString());

        // then
        assertThat(resource).isNotNull();
        assertThat(resource.contentLength()).isEqualTo(content.length());
        assertThat(new String(resource.getInputStream().readAllBytes())).isEqualTo(content);
    }

    @Test
    void readFile_nonExistentFile_throwsException() {
        // given
        String nonExistentFile = "missing.txt";

        // when + then
        assertThrows(NotFoundException.class, () -> storageService.readFile(nonExistentFile, tempRoot.toString()),
            "Should throw exception for non-existent file");
    }
}
