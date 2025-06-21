package at.ac.tuwien.sepr.groupphase.backend.integrationtest;

import at.ac.tuwien.sepr.groupphase.backend.config.properties.SecurityProperties;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.DocumentEndpoint;
import at.ac.tuwien.sepr.groupphase.backend.mapper.TripMapper;
import at.ac.tuwien.sepr.groupphase.backend.service.DocumentsService;
import at.ac.tuwien.sepr.groupphase.backend.service.LocationService;
import at.ac.tuwien.sepr.groupphase.backend.service.TripService;
import jakarta.validation.ValidationException;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = DocumentEndpoint.class)
@ActiveProfiles({"test", "generateData"})
class DocumentEndpointTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DocumentsService documentsService;

    @MockitoBean
    private TripService tripService;

    @MockitoBean
    private LocationService locationService;

    @MockitoBean
    private TripMapper tripMapper;

    @MockitoBean
    private SecurityProperties securityProperties;

    @InjectMocks
    private DocumentEndpoint documentEndpoint;

    @Test
    @WithMockUser(roles = "USER")
    void uploadDocumentToTrip_shouldReturnCreatedAndCallService() throws Exception {
        // Arrange: create a fake file
        String expectedName = "test.txt";
        String expectedContent = """
            On sweet plum blossoms
            The sun rises suddenly.
            Look, a mountain path! ~ Matsuo Basho""";
        MockMultipartFile file = new MockMultipartFile(
            "document",                  // form field name
            expectedName,                 // original filename
            MediaType.TEXT_PLAIN_VALUE,  // content type
            expectedContent.getBytes()  // file content
        );

        long tripId = 42L;

        // Act: perform multipart POST
        mockMvc.perform(multipart("/api/v1/documents/trips/{id}", tripId)
                .file(file)
                .with(csrf())  // enable CSRF since we're secured
            )
            .andExpect(status().isCreated());

        // Assert: service was called with the same file and trip ID
        ArgumentCaptor<MockMultipartFile> fileCaptor = ArgumentCaptor.forClass(MockMultipartFile.class);
        ArgumentCaptor<Long> idCaptor = ArgumentCaptor.forClass(Long.class);

        verify(documentsService).saveTripDocument(fileCaptor.capture(), idCaptor.capture());

        MockMultipartFile capturedFile = fileCaptor.getValue();
        Long capturedId = idCaptor.getValue();

        // check the file metadata and content
        assertThat(capturedFile.getOriginalFilename()).isEqualTo(expectedName);
        assertThat(capturedFile.getContentType()).isEqualTo(MediaType.TEXT_PLAIN_VALUE);
        assertThat(new String(capturedFile.getBytes())).isEqualTo(expectedContent);
        // check the path variable
        assertThat(capturedId).isEqualTo(tripId);
    }

    @Test
    @WithMockUser(roles = "USER")
    void uploadInvalidDocumentToTrip_shouldReturnUnprocessableEntity() throws Exception {
        // Arrange: create a fake invalid file with no content
        MockMultipartFile file = new MockMultipartFile(
            "document",
            "",
            MediaType.TEXT_PLAIN_VALUE,
            new byte[0]
        );

        long tripId = 42L;

        doThrow(new ValidationException()).when(documentsService).saveTripDocument(any(MultipartFile.class), eq(tripId));
        // Act: perform multipart POST
        mockMvc.perform(multipart("/api/v1/documents/trips/{id}", tripId)
                .file(file)
                .with(csrf())  // enable CSRF since we're secured
            )
            .andExpect(status().isUnprocessableEntity());
    }


    @Test
    @WithMockUser(roles = "USER")
    void uploadDocumentToLocation_shouldReturnCreatedAndCallService() throws Exception {
        // Arrange: create a fake file
        String expectedName = "test.txt";
        String expectedContent = """
            O snail
            Climb Mount Fuji,
            But slowly, slowly! ~ Kobayashi Issa""";
        MockMultipartFile file = new MockMultipartFile(
            "document",                  // form field name
            expectedName,                 // original filename
            MediaType.TEXT_PLAIN_VALUE,  // content type
            expectedContent.getBytes()  // file content
        );

        long tripId = 42L;
        long locationId = 42L;

        // Act: perform multipart POST
        mockMvc.perform(multipart("/api/v1/documents/trips/{id}/{locationId}", tripId, locationId)
                .file(file)
                .with(csrf())
            )
            .andExpect(status().isCreated());

        // Assert: service was called with the same file and trip ID
        ArgumentCaptor<MockMultipartFile> fileCaptor = ArgumentCaptor.forClass(MockMultipartFile.class);
        ArgumentCaptor<Long> tripIdCaptor = ArgumentCaptor.forClass(Long.class);
        ArgumentCaptor<Long> locationIdCaptor = ArgumentCaptor.forClass(Long.class);


        verify(documentsService).saveLocationDocument(fileCaptor.capture(), tripIdCaptor.capture(), locationIdCaptor.capture());

        MockMultipartFile capturedFile = fileCaptor.getValue();
        Long capturedTripId = tripIdCaptor.getValue();
        Long capturedLocationId = tripIdCaptor.getValue();

        // check the file metadata and content
        assertThat(capturedFile.getOriginalFilename()).isEqualTo(expectedName);
        assertThat(capturedFile.getContentType()).isEqualTo(MediaType.TEXT_PLAIN_VALUE);
        assertThat(new String(capturedFile.getBytes())).isEqualTo(expectedContent);
        // check the path variable
        assertThat(capturedTripId).isEqualTo(tripId);
        assertThat(capturedLocationId).isEqualTo(locationId);
    }

    @Test
    @WithMockUser(roles = "USER")
    void uploadInvalidDocumentToLocation_shouldReturnUnprocessableEntity() throws Exception {
        // Arrange: create a fake invalid file with no content
        MockMultipartFile file = new MockMultipartFile(
            "document",
            "",
            MediaType.TEXT_PLAIN_VALUE,
            new byte[0]
        );

        long tripId = 42L;
        long locationId = 12L;

        doThrow(new ValidationException()).when(documentsService).saveLocationDocument(any(MultipartFile.class), eq(tripId), eq(locationId));
        mockMvc.perform(multipart("/api/v1/documents/trips/{id}/{locationId}", tripId, locationId)
                .file(file)
                .with(csrf())
            )
            .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @WithMockUser(roles = "USER")
    void listTripDocuments_shouldReturnOkAndDocumentsList() throws Exception {
        // Arrange
        long tripId = 42L;
        List<String> expectedDocuments = Arrays.asList("document1.txt", "document2.pdf", "image.jpg");

        // Mock the service response
        when(documentsService.listTripDocuments(eq(tripId))).thenReturn(expectedDocuments);

        // Act & Assert
        MvcResult result = mockMvc.perform(get("/api/v1/documents/trips/{trip_id}", tripId)
                .with(csrf()))
            .andExpect(status().isOk())
            .andExpect(content().json("[\"document1.txt\",\"document2.pdf\",\"image.jpg\"]"))
            .andReturn();

        // Verify the service was called with the correct trip ID
        verify(documentsService).listTripDocuments(eq(tripId));
    }

    @Test
    @WithMockUser(roles = "USER")
    void listTripDocuments_emptyList_shouldReturnOkAndEmptyList() throws Exception {
        // Arrange
        long tripId = 42L;
        List<String> emptyList = List.of();

        // Mock the service response
        when(documentsService.listTripDocuments(eq(tripId))).thenReturn(emptyList);

        // Act & Assert
        mockMvc.perform(get("/api/v1/documents/trips/{trip_id}", tripId)
                .with(csrf()))
            .andExpect(status().isOk())
            .andExpect(content().json("[]"))
            .andReturn();

        // Verify the service was called with the correct trip ID
        verify(documentsService).listTripDocuments(eq(tripId));
    }

    @Test
    @WithMockUser(roles = "USER")
    void listLocationDocuments_shouldReturnOkAndDocumentsList() throws Exception {
        // Arrange
        long tripId = 42L;
        long locationId = 12L;
        List<String> expectedDocuments = Arrays.asList("location_doc1.txt", "location_image.jpg");

        // Mock the service response
        when(documentsService.listLocationDocuments(eq(tripId), eq(locationId))).thenReturn(expectedDocuments);

        // Act & Assert
        mockMvc.perform(get("/api/v1/documents/trips/{trip_id}/{location_id}", tripId, locationId)
                .with(csrf()))
            .andExpect(status().isOk())
            .andExpect(content().json("[\"location_doc1.txt\",\"location_image.jpg\"]"))
            .andReturn();

        // Verify the service was called with the correct IDs
        verify(documentsService).listLocationDocuments(eq(tripId), eq(locationId));
    }

    @Test
    @WithMockUser(roles = "USER")
    void listLocationDocuments_emptyList_shouldReturnOkAndEmptyList() throws Exception {
        // Arrange
        long tripId = 42L;
        long locationId = 12L;
        List<String> emptyList = List.of();

        // Mock the service response
        when(documentsService.listLocationDocuments(eq(tripId), eq(locationId))).thenReturn(emptyList);

        // Act & Assert
        mockMvc.perform(get("/api/v1/documents/trips/{trip_id}/{location_id}", tripId, locationId)
                .with(csrf()))
            .andExpect(status().isOk())
            .andExpect(content().json("[]"))
            .andReturn();

        // Verify the service was called with the correct IDs
        verify(documentsService).listLocationDocuments(eq(tripId), eq(locationId));
    }

    @Test
    @WithMockUser(roles = "USER")
    void deleteDocumentFromTrip_shouldReturnNoContentAndCallService() throws Exception {
        // Arrange
        long tripId = 42L;
        String fileName = "test.txt";

        // Act & Assert
        mockMvc.perform(delete("/api/v1/documents/trips/{id}/{file_name}", tripId, fileName)
                .with(csrf()))
            .andExpect(status().isNoContent());

        // Verify the service was called with the correct IDs
        verify(documentsService).deleteTripDocumentByName(eq(tripId), eq(fileName));
    }

    @Test
    @WithMockUser(roles = "USER")
    void deleteDocumentFromLocation_shouldReturnNoContentAndCallService() throws Exception {
        // Arrange
        long tripId = 42L;
        long locationId = 12L;
        String fileName = "test.txt";

        // Act & Assert
        mockMvc.perform(delete("/api/v1/documents/trips/{trip_id}/{location_id}/{file_name}", tripId, locationId, fileName)
                .with(csrf()))
            .andExpect(status().isNoContent());

        // Verify the service was called with the correct IDs
        verify(documentsService).deleteLocationDocumentByName(eq(tripId), eq(locationId), eq(fileName));
    }

    @Test
    @WithMockUser(roles = "USER")
    void downloadDocumentFromTrip_shouldReturnOkAndCallService() throws Exception {
        // Arrange
        long tripId = 42L;
        String fileName = "test.txt";

        // Act & Assert
        mockMvc.perform(get("/api/v1/documents/trips/{trip_id}/{file_name}/download", tripId, fileName)
                .with(csrf()))
            .andExpect(status().isOk());

        // Verify the service was called with the correct IDs
        verify(documentsService).getTripDocumentByName(eq(tripId), eq(fileName));
    }

    @Test
    @WithMockUser(roles = "USER")
    void downloadDocumentFromLocation_shouldReturnOkAndCallService() throws Exception {
        // Arrange
        long tripId = 42L;
        long locationId = 12L;
        String fileName = "test.txt";

        // Act & Assert
        mockMvc.perform(get("/api/v1/documents/trips/{trip_id}/{location_id}/{file_name}/download", tripId, locationId, fileName)
                .with(csrf()))
            .andExpect(status().isOk());

        // Verify the service was called with the correct IDs
        verify(documentsService).getLocationDocumentByName(eq(tripId), eq(locationId), eq(fileName));
    }

    @Test
    @WithMockUser(roles = "USER")
    void uploadDocumentToTransportation_shouldReturnCreatedAndCallService() throws Exception {
        String expectedName = "ticket.pdf";
        String expectedContent = "Transportation ticket";
        MockMultipartFile file = new MockMultipartFile(
            "document", expectedName, MediaType.APPLICATION_PDF_VALUE, expectedContent.getBytes()
        );

        long tripId = 42L;
        long transportationId = 12L;

        mockMvc.perform(multipart("/api/v1/documents/trips/{trip_id}/transportation/{transportation_id}", tripId, transportationId)
                .file(file)
                .with(csrf()))
            .andExpect(status().isCreated());

        ArgumentCaptor<MockMultipartFile> fileCaptor = ArgumentCaptor.forClass(MockMultipartFile.class);
        ArgumentCaptor<Long> tripIdCaptor = ArgumentCaptor.forClass(Long.class);
        ArgumentCaptor<Long> transportationIdCaptor = ArgumentCaptor.forClass(Long.class);

        verify(documentsService).saveTransportationDocument(fileCaptor.capture(), tripIdCaptor.capture(), transportationIdCaptor.capture());

        assertThat(fileCaptor.getValue().getOriginalFilename()).isEqualTo(expectedName);
        assertThat(new String(fileCaptor.getValue().getBytes())).isEqualTo(expectedContent);
        assertThat(tripIdCaptor.getValue()).isEqualTo(tripId);
        assertThat(transportationIdCaptor.getValue()).isEqualTo(transportationId);
    }

    @Test
    @WithMockUser(roles = "USER")
    void uploadInvalidDocumentToTransportation_shouldReturnUnprocessableEntity() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
            "document", "", MediaType.APPLICATION_PDF_VALUE, new byte[0]
        );

        long tripId = 42L;
        long transportationId = 12L;

        doThrow(new ValidationException()).when(documentsService).saveTransportationDocument(any(MultipartFile.class), eq(tripId), eq(transportationId));

        mockMvc.perform(multipart("/api/v1/documents/trips/{trip_id}/transportation/{transportation_id}", tripId, transportationId)
                .file(file)
                .with(csrf()))
            .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @WithMockUser(roles = "USER")
    void downloadDocumentFromTransportation_shouldReturnOkAndCallService() throws Exception {
        long tripId = 42L;
        long transportationId = 12L;
        String fileName = "ticket.pdf";

        mockMvc.perform(get("/api/v1/documents/trips/{trip_id}/transportation/{transportation_id}/{file_name}/download",
                tripId, transportationId, fileName)
                .with(csrf()))
            .andExpect(status().isOk());

        verify(documentsService).getTransportationDocumentByName(eq(tripId), eq(transportationId), eq(fileName));
    }

    @Test
    @WithMockUser(roles = "USER")
    void deleteDocumentFromTransportation_shouldReturnNoContentAndCallService() throws Exception {
        long tripId = 42L;
        long transportationId = 12L;
        String fileName = "ticket.pdf";

        mockMvc.perform(delete("/api/v1/documents/trips/{trip_id}/transportation/{transportation_id}/{file_name}",
                tripId, transportationId, fileName)
                .with(csrf()))
            .andExpect(status().isNoContent());

        verify(documentsService).deleteTransportationDocumentByName(eq(tripId), eq(transportationId), eq(fileName));
    }
}
