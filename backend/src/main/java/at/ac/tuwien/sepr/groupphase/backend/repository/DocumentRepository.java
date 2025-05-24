package at.ac.tuwien.sepr.groupphase.backend.repository;

import jakarta.validation.constraints.NotBlank;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Collection;

public interface DocumentRepository {
    void saveFile(MultipartFile file, String directory) throws IOException;

    Resource readFile(@NotBlank String file, @NotBlank String folderPath) throws IOException;

    void deleteFile(String file, String directory) throws IOException;

    Collection<String> listFiles(String directory);
}
