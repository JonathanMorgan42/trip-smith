package at.ac.tuwien.sepr.groupphase.backend.repository;

import jakarta.validation.constraints.NotBlank;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Collection;

public interface DocumentRepository {
    void saveFile(MultipartFile file, String directory) throws IOException;

    File readFile(@NotBlank String file, @NotBlank String folderPath) throws IOException;

    void deleteFile(String file, String directory) throws IOException;

    Collection<String> listFiles(String directory);

    void moveFiles(String fromPath, String toPath) throws IOException;
}
