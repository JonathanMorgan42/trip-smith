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

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Transactional
@ActiveProfiles({"test", "generateData"})
public class LocationEndpointTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void createLocationAddress_success() throws Exception {
        LocationCreateDto locationCreateDto =
            new LocationCreateDto(-1L, 1.337, 420.69, "Austria", "Vienna", "1060", "14. test street, 1060, Vienna, AT", LocationType.ADDRESS);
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
        assertTrue(responseBody.contains("\"type\":\"ADDRESS\""));
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void createLocationCity_success() throws Exception {
        LocationCreateDto locationCreateDto =
            new LocationCreateDto(-1L, 1.337, 420.69, "Austria", "Vienna", null, null, LocationType.CITY);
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
            new LocationCreateDto(-1L, 1.337, 420.69, "Austria", null, null, null, LocationType.COUNTRY);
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
    public void createLocationAddress_noCountry() throws Exception {
        LocationCreateDto locationCreateDto =
            new LocationCreateDto(-1L, 1.337, 420.69, null, "Vienna", "1060", "14. test street, 1060, Vienna, AT", LocationType.ADDRESS);

        mockMvc.perform(post("/api/v1/locations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(locationCreateDto)))
            .andExpect(status().isUnprocessableEntity())
            .andReturn();
    }

    // TODO: when we have a GET endpoint that returns the whole tree please add a orphan test.
    // So: Create a city location and then create a country location and then get the whole tree of that country location. If the tree is correct,
    // i.e. the country location has the city location as a child the test should succeed.
}
