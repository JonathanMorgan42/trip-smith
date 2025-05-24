package at.ac.tuwien.sepr.groupphase.backend.repository;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Collection;

public interface DocumentRepository {
    void saveFile(MultipartFile file, String directory) throws IOException;

    void deleteFile(String file, String directory) throws IOException;

    Collection<String> listFiles(String directory);
}
