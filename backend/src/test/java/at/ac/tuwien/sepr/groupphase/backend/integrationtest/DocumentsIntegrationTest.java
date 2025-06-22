package at.ac.tuwien.sepr.groupphase.backend.integrationtest;

import at.ac.tuwien.sepr.groupphase.backend.repository.impl.FileSystemDocumentRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.DocumentsService;
import at.ac.tuwien.sepr.groupphase.backend.service.TripNotificationsService;
import at.ac.tuwien.sepr.groupphase.backend.service.TripService;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.DocumentServiceImpl;
import at.ac.tuwien.sepr.groupphase.backend.utils.IntegrationTestUtils;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mockito;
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
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;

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
    @MockitoBean
    private TripService tripService;


    @BeforeAll
    static void init(@TempDir Path tempDir) {
        storageRoot = tempDir;
    }

    @BeforeEach
    void setUp() {
        Mockito.when(tripService.getTripEntityById(any())).thenReturn(null);
    }

    private void uploadDocument(ClassPathResource document, Long tripId, Long locationId, String token) throws IOException {
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("document", document);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        headers.setBearerAuth(token);

        HttpEntity<MultiValueMap<String, Object>> request = new HttpEntity<>(body, headers);

        String url = "http://localhost:" + port + "/api/v1/documents/trips/";
        if (locationId != null) {
            url += tripId + "/" + locationId;
        } else {
            url += tripId;
        }

        ResponseEntity<Void> resp = restTemplate.exchange(
            url,
            HttpMethod.POST,
            request,
            Void.class
        );
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.CREATED);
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

    @Test
    void listDocumentsForTrip_returnsListOfDocumentNames() throws IOException {
        // given
        ClassPathResource sample1 = new ClassPathResource("test-files/amazing_test_picture_1.jpeg");
        ClassPathResource sample2 = new ClassPathResource("test-files/amazing_test_picture_2.jpeg");
        Long tripId = -10L;
        String token = IntegrationTestUtils.register(port, restTemplate);

        uploadDocument(sample1, tripId, null, token);
        uploadDocument(sample2, tripId, null, token);

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + token);
        HttpEntity<Void> request = new HttpEntity<>(headers);

        // when
        ResponseEntity<List<String>> resp = restTemplate.exchange(
            "http://localhost:" + port + "/api/v1/documents/trips/{tripId}",
            HttpMethod.GET,
            request,
            new org.springframework.core.ParameterizedTypeReference<>() {
            },
            tripId
        );

        // then
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(resp.getBody()).containsExactlyInAnyOrder(
            "amazing_test_picture_1.jpeg",
            "amazing_test_picture_2.jpeg"
        );
    }

    @Test
    void listDocumentsForLocation_returnsListOfDocumentNames() throws IOException {
        // given
        ClassPathResource sample1 = new ClassPathResource("test-files/amazing_test_picture_1.jpeg");
        ClassPathResource sample2 = new ClassPathResource("test-files/amazing_test_picture_2.jpeg");
        Long tripId = -4L;
        Long locationId = -2L;
        String token = IntegrationTestUtils.register(port, restTemplate);

        uploadDocument(sample1, tripId, locationId, token);
        uploadDocument(sample2, tripId, locationId, token);

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + token);
        HttpEntity<Void> request = new HttpEntity<>(headers);

        // when
        ResponseEntity<List<String>> resp = restTemplate.exchange(
            "http://localhost:" + port + "/api/v1/documents/trips/{tripId}/{locationId}",
            HttpMethod.GET,
            request,
            new org.springframework.core.ParameterizedTypeReference<>() {
            },
            tripId,
            locationId
        );

        // then
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(resp.getBody()).containsExactlyInAnyOrder(
            "amazing_test_picture_1.jpeg",
            "amazing_test_picture_2.jpeg"
        );
    }

    @Test
    void deleteDocumentFromTrip_deletesFileAndReturnsNoContent() throws IOException {
        // given
        ClassPathResource sample = new ClassPathResource("test-files/amazing_test_picture_1.jpeg");
        Long tripId = -5L;
        String token = IntegrationTestUtils.register(port, restTemplate);
        uploadDocument(sample, tripId, null, token);

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + token);
        HttpEntity<Void> request = new HttpEntity<>(headers);

        // when
        ResponseEntity<Void> deleteResp = restTemplate.exchange(
            "http://localhost:" + port + "/api/v1/documents/trips/{tripId}/{fileName}",
            HttpMethod.DELETE,
            request,
            Void.class,
            tripId,
            "amazing_test_picture_1.jpeg"
        );

        // then
        assertThat(deleteResp.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        try (var stream = Files.list(storageRoot.resolve("trips").resolve(String.valueOf(tripId)))) {
            assertThat(stream.count()).isEqualTo(0);
        }
    }

    @Test
    void deleteDocumentFromLocation_deletesFileAndReturnsNoContent() throws IOException {
        // given
        ClassPathResource sample = new ClassPathResource("test-files/amazing_test_picture_1.jpeg");
        Long tripId = -6L;
        Long locationId = -3L;
        String token = IntegrationTestUtils.register(port, restTemplate);
        uploadDocument(sample, tripId, locationId, token);

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + token);
        HttpEntity<Void> request = new HttpEntity<>(headers);

        // when
        ResponseEntity<Void> deleteResp = restTemplate.exchange(
            "http://localhost:" + port + "/api/v1/documents/trips/{tripId}/{locationId}/{fileName}",
            HttpMethod.DELETE,
            request,
            Void.class,
            tripId,
            locationId,
            "amazing_test_picture_1.jpeg"
        );

        // then
        assertThat(deleteResp.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        try (var stream = Files.list(storageRoot.resolve("trips").resolve(String.valueOf(tripId)).resolve("locations").resolve(String.valueOf(locationId)))) {
            assertThat(stream.count()).isEqualTo(0);
        }
    }

    @Test
    void downloadDocumentFromTrip_returnsFileContent() throws IOException {
        // given
        ClassPathResource sample = new ClassPathResource("test-files/amazing_test_picture_1.jpeg");
        Long tripId = -11L;
        String token = IntegrationTestUtils.register(port, restTemplate);
        uploadDocument(sample, tripId, null, token);

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + token);
        HttpEntity<Void> request = new HttpEntity<>(headers);

        // when
        ResponseEntity<byte[]> downloadResp = restTemplate.exchange(
            "http://localhost:" + port + "/api/v1/documents/trips/{tripId}/{fileName}/download",
            HttpMethod.GET,
            request,
            byte[].class,
            tripId,
            "amazing_test_picture_1.jpeg"
        );

        // then
        assertThat(downloadResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(downloadResp.getBody()).isNotEmpty();
        assertThat(downloadResp.getHeaders().getContentType()).isEqualTo(MediaType.IMAGE_JPEG);
        assertThat(downloadResp.getHeaders().getContentLength()).isEqualTo(sample.contentLength());
    }

    @Test
    void downloadDocumentFromLocation_returnsFileContent() throws IOException {
        // given
        ClassPathResource sample = new ClassPathResource("test-files/amazing_test_picture_1.jpeg");
        Long tripId = -12L;
        Long locationId = -5L;
        String token = IntegrationTestUtils.register(port, restTemplate);
        uploadDocument(sample, tripId, locationId, token);

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + token);
        HttpEntity<Void> request = new HttpEntity<>(headers);

        // when
        ResponseEntity<byte[]> downloadResp = restTemplate.exchange(
            "http://localhost:" + port + "/api/v1/documents/trips/{tripId}/{locationId}/{fileName}/download",
            HttpMethod.GET,
            request,
            byte[].class,
            tripId,
            locationId,
            "amazing_test_picture_1.jpeg"
        );

        // then
        assertThat(downloadResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(downloadResp.getBody()).isNotEmpty();
        assertThat(downloadResp.getHeaders().getContentType()).isEqualTo(MediaType.IMAGE_JPEG);
        assertThat(downloadResp.getHeaders().getContentLength()).isEqualTo(sample.contentLength());
    }

    @Test
    void uploadTwoDocumentsWithSameName_listsAllDocuments() throws IOException {
        // given
        ClassPathResource sample1 = new ClassPathResource("test-files/amazing_test_picture_1.jpeg");
        Long tripId = -13L;
        String token = IntegrationTestUtils.register(port, restTemplate);

        uploadDocument(sample1, tripId, null, token);
        uploadDocument(sample1, tripId, null, token);

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + token);
        HttpEntity<Void> request = new HttpEntity<>(headers);

        // when
        ResponseEntity<List<String>> resp = restTemplate.exchange(
            "http://localhost:" + port + "/api/v1/documents/trips/{tripId}",
            HttpMethod.GET,
            request,
            new org.springframework.core.ParameterizedTypeReference<>() {
            },
            tripId
        );

        // then
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(resp.getBody()).hasSize(2);
        assertThat(resp.getBody()).containsExactlyInAnyOrder(
            "amazing_test_picture_1.jpeg",
            "amazing_test_picture_1 (1).jpeg"
        );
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
        DocumentsService documentsService(TripService tripService, TripNotificationsService notificationsService) throws IOException {
            return new DocumentServiceImpl(new FileSystemDocumentRepository(storageRoot), tripService, notificationsService);
        }
    }
}
