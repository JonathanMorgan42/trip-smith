package at.ac.tuwien.sepr.groupphase.backend.repository.impl;

import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.repository.DocumentRepository;
import io.jsonwebtoken.lang.Collections;
import jakarta.validation.ValidationException;
import jakarta.validation.constraints.NotBlank;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.invoke.MethodHandles;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Collection;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
public class FileSystemDocumentRepository implements DocumentRepository {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    private final Path rootLocation;

    public FileSystemDocumentRepository() throws IOException {
        this(Paths.get("documents"));
    }

    // used for testing to inject a temporaryDirectory that gets cleaned up by JUnit
    public FileSystemDocumentRepository(Path rootLocation) throws IOException {
        this.rootLocation = rootLocation;
        Files.createDirectories(rootLocation);
    }

    private Path handleDuplicateFilename(Path filePath) {
        LOGGER.debug("Handling duplicate filename for file {}", filePath);

        if (!Files.exists(filePath)) {
            return filePath;
        }

        Path parent = filePath.getParent();
        String filename = filePath.getFileName().toString();
        String name = filename;
        String extension = "";

        int dotIndex = filename.lastIndexOf('.');
        if (dotIndex > 0) {
            name = filename.substring(0, dotIndex);
            extension = filename.substring(dotIndex);
        }

        Pattern pattern = Pattern.compile(Pattern.quote(name) + " \\((\\d+)\\)" + Pattern.quote(extension));
        int maxNumber = 0;

        try (Stream<Path> files = Files.list(parent)) {
            for (Path file : files.toList()) {
                String currentName = file.getFileName().toString();
                Matcher matcher = pattern.matcher(currentName);
                if (matcher.matches()) {
                    maxNumber = Math.max(maxNumber, Integer.parseInt(matcher.group(1)));
                }
            }
        } catch (IOException e) {
            LOGGER.error("Error listing files: {}", e.getMessage());
        }

        Path newFileName = parent.resolve(name + " (" + (maxNumber + 1) + ")" + extension);
        LOGGER.debug("Renaming file {} ito {}", filename, newFileName);
        return newFileName;
    }

    @Override
    public void saveFile(MultipartFile file, String folderPath) throws IOException {
        LOGGER.debug("Saving file {} for folder {}", file.getOriginalFilename(), folderPath);

        String filename = StringUtils.cleanPath(Objects.requireNonNull(file.getOriginalFilename()));
        String directory = StringUtils.cleanPath(folderPath);

        Path directoryPath = rootLocation.resolve(directory).normalize();
        Path filePath = handleDuplicateFilename(directoryPath.resolve(filename).normalize());
        Files.createDirectories(directoryPath);

        try (InputStream in = file.getInputStream()) {
            Files.copy(in, filePath, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    @Override
    public File readFile(@NotBlank String file, @NotBlank String folderPath) throws IOException {
        LOGGER.debug("Reading file {} for folder {}", file, folderPath);

        String filename = StringUtils.cleanPath(Objects.requireNonNull(file));
        String directory = StringUtils.cleanPath(folderPath);

        Path directoryPath = rootLocation.resolve(directory).normalize();
        Path filePath = directoryPath.resolve(filename).normalize();

        if (!Files.exists(filePath)) {
            throw new NotFoundException("File not found");
        }

        return filePath.toFile();
    }

    @Override
    public void deleteFile(String fileName, String directory) throws IOException {
        LOGGER.debug("Deleting file {} for folder {}", fileName, directory);
        Files.deleteIfExists(rootLocation.resolve(StringUtils.cleanPath(directory)).resolve(StringUtils.cleanPath(fileName)).normalize());
    }

    @Override
    public Collection<String> listFiles(String path) {
        LOGGER.debug("Listing files for folder {}", path);
        File directory = rootLocation.resolve(path).normalize().toFile();

        if (!directory.exists()) {
            return Collections.of();
        }

        File[] files = directory.listFiles();

        if (files == null) {
            throw new ValidationException("Path '" + path + "' is not a directory");
        }

        return Stream.of(Objects.requireNonNull(directory.listFiles()))
            .filter(file -> !file.isDirectory())
            .map(File::getName)
            .collect(Collectors.toSet());
    }

    @Override
    public void moveFiles(String fromPath, String toPath) throws IOException {
        Path sourceDir = rootLocation.resolve(fromPath).normalize();
        Path targetDir = rootLocation.resolve(toPath).normalize();

        Files.createDirectories(targetDir);

        File[] files = sourceDir.toFile().listFiles();
        if (files == null) {
            return;
        }
        for (File file : files) {
            if (file.isFile()) {
                Path targetFile = targetDir.resolve(file.getName()).normalize();
                Files.copy(file.toPath(), targetFile, StandardCopyOption.REPLACE_EXISTING);
                Files.delete(file.toPath());
            }
        }
    }
}
