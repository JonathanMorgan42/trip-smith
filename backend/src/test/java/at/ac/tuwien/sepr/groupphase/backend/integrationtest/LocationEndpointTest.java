package at.ac.tuwien.sepr.groupphase.backend.integrationtest;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.LocationCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.LocationType;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles({"test", "generateData"})
@Transactional
public class LocationEndpointTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void createLocationPlace_success() throws Exception {
        LocationCreateDto locationCreateDto =
            new LocationCreateDto(-1L, 1.337, 420.69, "Austria", "Vienna", "1060", "14. test street, 1060, Vienna, AT",
                LocalDate.of(2222, 2, 2), LocalDate.of(2223, 2, 2), LocationType.PLACE);
        MvcResult mvcResult = mockMvc.perform(post("/api/v1/locations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(locationCreateDto)))
            .andExpect(status().isCreated())
            .andReturn();

        String responseBody = mvcResult.getResponse().getContentAsString();
        assertTrue(responseBody.contains("\"tripId\":-1"));
        assertTrue(responseBody.contains("\"latitude\":1.337"));
        assertTrue(responseBody.contains("\"longitude\":420.69"));
        assertTrue(responseBody.contains("\"country\":\"Austria\""));
        assertTrue(responseBody.contains("\"city\":\"Vienna\""));
        assertTrue(responseBody.contains("\"postalCode\":\"1060\""));
        assertTrue(responseBody.contains("\"formattedAddress\":\"14. test street, 1060, Vienna, AT\""));
        assertTrue(responseBody.contains("\"startDate\":\"2222-02-02\""));
        assertTrue(responseBody.contains("\"endDate\":\"2223-02-02\""));
        assertTrue(responseBody.contains("\"type\":\"PLACE\""));
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void createLocationCity_success() throws Exception {
        LocationCreateDto locationCreateDto =
            new LocationCreateDto(-1L, 1.337, 420.69, "Austria", "Vienna", null, null,
                LocalDate.of(2222, 2, 2), LocalDate.of(2223, 2, 2), LocationType.CITY);
        MvcResult mvcResult = mockMvc.perform(post("/api/v1/locations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(locationCreateDto)))
            .andExpect(status().isCreated())
            .andReturn();

        String responseBody = mvcResult.getResponse().getContentAsString();
        assertTrue(responseBody.contains("\"tripId\":-1"));
        assertTrue(responseBody.contains("\"latitude\":1.337"));
        assertTrue(responseBody.contains("\"longitude\":420.69"));
        assertTrue(responseBody.contains("\"country\":\"Austria\""));
        assertTrue(responseBody.contains("\"city\":\"Vienna\""));
        assertTrue(responseBody.contains("\"type\":\"CITY\""));
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void createLocationCountry_success() throws Exception {
        LocationCreateDto locationCreateDto =
            new LocationCreateDto(-1L, 1.337, 420.69, "Austria", null, null, null,
                LocalDate.of(2222, 2, 2), LocalDate.of(2223, 2, 2), LocationType.COUNTRY);
        MvcResult mvcResult = mockMvc.perform(post("/api/v1/locations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(locationCreateDto)))
            .andExpect(status().isCreated())
            .andReturn();

        String responseBody = mvcResult.getResponse().getContentAsString();
        assertTrue(responseBody.contains("\"tripId\":-1"));
        assertTrue(responseBody.contains("\"latitude\":1.337"));
        assertTrue(responseBody.contains("\"longitude\":420.69"));
        assertTrue(responseBody.contains("\"country\":\"Austria\""));
        assertTrue(responseBody.contains("\"type\":\"COUNTRY\""));
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void createLocationPlace_invalidLocationType() throws Exception {
        LocationCreateDto locationCreateDto =
            new LocationCreateDto(-1L, 1.337, 420.69, null, "Vienna", "1060", "14. test street, 1060, Vienna, AT",
                LocalDate.of(2222, 2, 2), LocalDate.of(2223, 2, 2), null);

        mockMvc.perform(post("/api/v1/locations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(locationCreateDto)))
            .andExpect(status().isUnprocessableEntity())
            .andReturn();
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void getLocations_success() throws Exception {
        MvcResult mvcResult = mockMvc.perform(get("/api/v1/locations/-1"))
            .andExpect(status().isOk())
            .andReturn();

        String responseBody = mvcResult.getResponse().getContentAsString();
        assertTrue(responseBody.contains(
            "[{\"id\":-1,\"tripId\":-1,\"latitude\":1.0,\"longitude\":1.0,\"country\":\"test\",\"startDate\":\"2222-02-02\",\"endDate\":\"2223-03-03\",\"type\":\"COUNTRY\",\"children\":[{\"id\":-2,\"tripId\":-1,\"latitude\":1.0,\"longitude\":1.0,\"country\":\"test\",\"city\":\"test\",\"postalCode\":\"1\",\"formattedAddress\":\"test\",\"startDate\":\"2222-02-02\",\"endDate\":\"2223-03-03\",\"type\":\"CITY\",\"children\":[{\"id\":-3,\"tripId\":null,\"latitude\":1.0,\"longitude\":1.0,\"country\":\"test\",\"city\":\"test\",\"postalCode\":\"1\",\"formattedAddress\":\"test\",\"startDate\":\"2222-02-02\",\"endDate\":\"2223-03-03\",\"type\":\"PLACE\"}]}]}]"
        ));
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void getLocations_orphans_success() throws Exception {
        MvcResult mvcResult = mockMvc.perform(get("/api/v1/locations/-2"))
            .andExpect(status().isOk())
            .andReturn();

        String responseBody = mvcResult.getResponse().getContentAsString();
        assertTrue(responseBody.contains(
            "[{\"id\":null,\"tripId\":-2,\"latitude\":0.0,\"longitude\":0.0,\"country\":\"orphans\",\"startDate\":\"2025-05-17\",\"endDate\":\"2025-05-22\",\"type\":\"COUNTRY\",\"children\":[{\"id\":-4,\"tripId\":-2,\"latitude\":1.0,\"longitude\":1.0,\"country\":null,\"city\":null,\"postalCode\":\"1\",\"formattedAddress\":\"orphan\",\"startDate\":\"2222-02-02\",\"endDate\":\"2223-03-03\",\"type\":\"PLACE\",\"children\":[]}]}]"
        ));
    }
}
