package at.ac.tuwien.sepr.groupphase.backend.integrationtest;

import at.ac.tuwien.sepr.groupphase.backend.repository.impl.FileSystemDocumentRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.DocumentsService;
import at.ac.tuwien.sepr.groupphase.backend.service.TripService;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.DocumentServiceImpl;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(DocumentsIntegrationTest.TestConfig.class)
@ActiveProfiles({"test", "generateData"})
public class DocumentsIntegrationTest {

    /**
     * JUnit supplies us a clean temp dir before any test runs.
     * We stash it here so our TestConfig can wire it into TripService.
     */
    private static Path storageRoot;
    @LocalServerPort
    private int port;
    @Autowired
    private TestRestTemplate restTemplate;

    @BeforeAll
    static void init(@TempDir Path tempDir) {
        storageRoot = tempDir;
    }

    @Test
    void saveDocument_withRealFile_savesFileToCorrectLocation() throws Exception {
        //given
        ClassPathResource sample = new ClassPathResource("test-files/amazing_test_picture_1.jpeg");
        Long tripId = -1L;
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("document", sample);
        String token = IntegrationTestUtils.register(port, restTemplate);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        headers.setBearerAuth(token);

        HttpEntity<MultiValueMap<String, Object>> request = new HttpEntity<>(body, headers);

        //when
        ResponseEntity<Void> resp = restTemplate.exchange(
            "http://localhost:" + port + "/api/v1/documents/trips/{id}",
            HttpMethod.POST,
            request,
            Void.class,
            tripId
        );

        //then
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        //verify exactly one file, with same name and same content length
        try (var stream = Files.list(storageRoot.resolve("trips").resolve(String.valueOf(tripId)))) {
            var files = stream.toList();
            assertThat(files).hasSize(1);
            Path saved = files.getFirst();
            assertThat(Files.isRegularFile(saved)).isTrue();
            assertThat(Files.size(saved)).isEqualTo(sample.contentLength());
            assertThat(saved.getFileName().toString()).isEqualTo("amazing_test_picture_1.jpeg");
        }
    }

    @Test
    void saveDocumentToLocation_withRealFile_savesFileToCorrectLocation() throws Exception {
        //given
        ClassPathResource sample = new ClassPathResource("test-files/amazing_test_picture_1.jpeg");
        Long tripId = -2L;
        Long locationId = -1L;
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("document", sample);
        String token = IntegrationTestUtils.register(port, restTemplate);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        headers.setBearerAuth(token);

        HttpEntity<MultiValueMap<String, Object>> request = new HttpEntity<>(body, headers);

        //when
        ResponseEntity<Void> resp = restTemplate.exchange(
            "http://localhost:" + port + "/api/v1/documents/trips/{tripId}/{locationId}",
            HttpMethod.POST,
            request,
            Void.class,
            tripId,
            locationId
        );

        //then
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        //verify exactly one file, with same name and same content length
        try (var stream = Files.list(storageRoot.resolve("trips").resolve(String.valueOf(tripId)).resolve("locations").resolve(String.valueOf(locationId)))) {
            var files = stream.toList();
            assertThat(files).hasSize(1);
            Path saved = files.getFirst();
            assertThat(Files.isRegularFile(saved)).isTrue();
            assertThat(Files.size(saved)).isEqualTo(sample.contentLength());
            assertThat(saved.getFileName().toString()).isEqualTo("amazing_test_picture_1.jpeg");
        }
    }

    @Test
    void saveDocumentToLocation_withTooBigFile_returnsPayloadTooLarge() throws Exception {
        //given
        ClassPathResource sample = new ClassPathResource("test-files/big_test_picture.jpeg");
        Long tripId = -1L;
        Long locationId = -1L;
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("document", sample);
        String token = IntegrationTestUtils.register(port, restTemplate);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        headers.setBearerAuth(token);

        HttpEntity<MultiValueMap<String, Object>> request = new HttpEntity<>(body, headers);

        //when
        ResponseEntity<Void> resp = restTemplate.exchange(
            "http://localhost:" + port + "/api/v1/documents/trips/{tripId}/{locationId}",
            HttpMethod.POST,
            request,
            Void.class,
            tripId,
            locationId
        );

        //then
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.PAYLOAD_TOO_LARGE);
    }


    /**
     * It constructs the real DocumentService with @TempDir path.
     * All other beans
     * come from the main application context unchanged.
     */
    @TestConfiguration
    static class TestConfig {
        @Bean
        @Primary
        DocumentsService documentsService() throws IOException {
            return new DocumentServiceImpl(new FileSystemDocumentRepository(storageRoot));
        }
    }
}
