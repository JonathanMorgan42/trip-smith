package at.ac.tuwien.sepr.groupphase.backend.repository.impl;

import at.ac.tuwien.sepr.groupphase.backend.repository.DocumentRepository;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Objects;

@Component
public class FileSystemDocumentRepository implements DocumentRepository {
    private final Path rootLocation;

    public FileSystemDocumentRepository() throws IOException {
        this(Paths.get("documents"));
    }

    // used for testing to inject a temporaryDirectory that gets cleaned up by JUnit
    public FileSystemDocumentRepository(Path rootLocation) throws IOException {
        this.rootLocation = rootLocation;
        Files.createDirectories(rootLocation);
    }

    @Override
    public void saveFile(MultipartFile file, String folderPath) throws IOException {
        String filename = StringUtils.cleanPath(Objects.requireNonNull(file.getOriginalFilename()));
        String directory = StringUtils.cleanPath(folderPath);

        Path directoryPath = rootLocation.resolve(directory).normalize();
        Path filePath = directoryPath.resolve(filename).normalize();
        Files.createDirectories(directoryPath);

        try (InputStream in = file.getInputStream()) {
            Files.copy(in, filePath, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
