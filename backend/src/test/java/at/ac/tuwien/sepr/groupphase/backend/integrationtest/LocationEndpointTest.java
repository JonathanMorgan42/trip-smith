package at.ac.tuwien.sepr.groupphase.backend.integrationtest;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.location.LocationCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.location.LocationUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Location;
import at.ac.tuwien.sepr.groupphase.backend.entity.LocationType;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles({"test", "generateData"})
@Transactional
@DirtiesContext
class LocationEndpointTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String DELIMITER = "\\n---\\n";

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    @DirtiesContext
    public void createLocationPlace_success() throws Exception {
        LocationCreateDto locationCreateDto =
            new LocationCreateDto(1.337, 420.69, "Austria", "Vienna", "1060", "14. test street, 1060, Vienna, AT",
                "Test Place", LocalDate.of(2222, 2, 2), LocalDate.of(2223, 2, 2), LocationType.PLACE);
        MvcResult mvcResult = mockMvc.perform(post("/api/v1/trips/-4/locations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(locationCreateDto)))
            .andExpect(status().isCreated())
            .andReturn();

        String responseBody = mvcResult.getResponse().getContentAsString();
        assertAll("JSON content",
            () -> assertTrue(responseBody.contains("\"tripId\":-4")),
            () -> assertTrue(responseBody.contains("\"latitude\":1.337")),
            () -> assertTrue(responseBody.contains("\"longitude\":420.69")),
            () -> assertTrue(responseBody.contains("\"country\":\"Austria\"")),
            () -> assertTrue(responseBody.contains("\"city\":\"Vienna\"")),
            () -> assertTrue(responseBody.contains("\"postalCode\":\"1060\"")),
            () -> assertTrue(responseBody.contains("\"formattedAddress\":\"14. test street, 1060, Vienna, AT\"")),
            () -> assertTrue(responseBody.contains("\"locationName\":\"Test Place\"")),
            () -> assertTrue(responseBody.contains("\"startDate\":\"2222-02-02\"")),
            () -> assertTrue(responseBody.contains("\"endDate\":\"2223-02-02\"")),
            () -> assertTrue(responseBody.contains("\"type\":\"PLACE\""))
        );

    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    @DirtiesContext
    public void createLocationPlaceGroups_success() throws Exception {
        LocationCreateDto locationCreateDto =
            new LocationCreateDto(1.337, 420.69, "test", "test", "1060", "address",
                "Test Place", LocalDate.of(2222, 4, 4), LocalDate.of(2223, 1, 1), LocationType.PLACE);
        MvcResult mvcResult = mockMvc.perform(post("/api/v1/trips/-1/locations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(locationCreateDto)))
            .andExpect(status().isCreated())
            .andReturn();

        String responseBody = mvcResult.getResponse().getContentAsString();
        assertAll("JSON content",
            () -> assertTrue(responseBody.contains("\"tripId\":-1")),
            () -> assertTrue(responseBody.contains("\"latitude\":1.337")),
            () -> assertTrue(responseBody.contains("\"longitude\":420.69")),
            () -> assertTrue(responseBody.contains("\"country\":\"test\"")),
            () -> assertTrue(responseBody.contains("\"city\":\"test\"")),
            () -> assertTrue(responseBody.contains("\"postalCode\":\"1060\"")),
            () -> assertTrue(responseBody.contains("\"formattedAddress\":\"address\"")),
            () -> assertTrue(responseBody.contains("\"locationName\":\"Test Place\"")),
            () -> assertTrue(responseBody.contains("\"startDate\":\"2222-04-04\"")),
            () -> assertTrue(responseBody.contains("\"endDate\":\"2223-01-01\"")),
            () -> assertTrue(responseBody.contains("\"type\":\"PLACE\""))
        );

        mvcResult = mockMvc.perform(get("/api/v1/trips/-1/locations"))
            .andExpect(status().isOk())
            .andReturn();

        String responseBody2 = mvcResult.getResponse().getContentAsString();
        Location[] response = objectMapper.readValue(responseBody2, Location[].class);

        // Assert correct tree structure
        assertAll("LocationType hierarchy",
            () -> assertEquals(LocationType.COUNTRY, response[0].getType()),
            () -> assertEquals(LocationType.CITY, response[0].getChildren().getFirst().getType()),
            () -> assertEquals(LocationType.PLACE, response[0].getChildren().getFirst().getChildren().get(0).getType()),
            () -> assertEquals(LocationType.PLACE, response[0].getChildren().getFirst().getChildren().get(1).getType())
        );

        Location justCreated = response[0].getChildren().getFirst().getChildren().get(1);
        assertAll("justCreated location fields",
            () -> assertEquals(1.337, justCreated.getLatitude()),
            () -> assertEquals(420.69, justCreated.getLongitude()),
            () -> assertEquals("test", justCreated.getCountry()),
            () -> assertEquals("test", justCreated.getCity()),
            () -> assertEquals("1060", justCreated.getPostalCode())
        );
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    @DirtiesContext
    public void createLocationCity_success() throws Exception {
        LocationCreateDto locationCreateDto =
            new LocationCreateDto(1.337, 420.69, "Austria", "Vienna", null, null, null,
                LocalDate.of(2222, 2, 2), LocalDate.of(2223, 2, 2), LocationType.CITY);
        MvcResult mvcResult = mockMvc.perform(post("/api/v1/trips/-4/locations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(locationCreateDto)))
            .andExpect(status().isCreated())
            .andReturn();

        String responseBody = mvcResult.getResponse().getContentAsString();
        assertAll("JSON content",
            () -> assertTrue(responseBody.contains("\"tripId\":-4")),
            () -> assertTrue(responseBody.contains("\"latitude\":1.337")),
            () -> assertTrue(responseBody.contains("\"longitude\":420.69")),
            () -> assertTrue(responseBody.contains("\"country\":\"Austria\"")),
            () -> assertTrue(responseBody.contains("\"city\":\"Vienna\"")),
            () -> assertTrue(responseBody.contains("\"type\":\"CITY\""))
        );
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    @DirtiesContext
    public void createLocationCountry_success() throws Exception {
        LocationCreateDto locationCreateDto =
            new LocationCreateDto(1.337, 420.69, "Austria", null, null, null, null,
                LocalDate.of(2222, 2, 2), LocalDate.of(2223, 2, 2), LocationType.COUNTRY);
        MvcResult mvcResult = mockMvc.perform(post("/api/v1/trips/-1/locations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(locationCreateDto)))
            .andExpect(status().isCreated())
            .andReturn();

        String responseBody = mvcResult.getResponse().getContentAsString();
        assertAll("JSON content",
            () -> assertTrue(responseBody.contains("\"tripId\":-1")),
            () -> assertTrue(responseBody.contains("\"latitude\":1.337")),
            () -> assertTrue(responseBody.contains("\"longitude\":420.69")),
            () -> assertTrue(responseBody.contains("\"country\":\"Austria\"")),
            () -> assertTrue(responseBody.contains("\"type\":\"COUNTRY\""))
        );
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    @DirtiesContext
    public void createLocationOrphan_success() throws Exception {
        LocationCreateDto locationCreateDto =
            new LocationCreateDto(1.337, 420.69, null, null, null, null, null,
                LocalDate.of(2222, 2, 2), LocalDate.of(2223, 2, 2), LocationType.PLACE);
        MvcResult mvcResult = mockMvc.perform(post("/api/v1/trips/-1/locations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(locationCreateDto)))
            .andExpect(status().isCreated())
            .andReturn();

        String responseBody = mvcResult.getResponse().getContentAsString();
        assertAll("JSON content",
            () -> assertTrue(responseBody.contains("\"tripId\":-1")),
            () -> assertTrue(responseBody.contains("\"latitude\":1.337")),
            () -> assertTrue(responseBody.contains("\"longitude\":420.69")),
            () -> assertTrue(responseBody.contains("\"country\":null")),
            () -> assertTrue(responseBody.contains("\"type\":\"PLACE\""))
        );
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void createLocation_invalidLocationType() throws Exception {
        LocationCreateDto locationCreateDto =
            new LocationCreateDto(1.337, 420.69, null, "Vienna", "1060", "14. test street, 1060, Vienna, AT",
                "Invalid Place", LocalDate.of(2222, 2, 2), LocalDate.of(2223, 2, 2), null);

        mockMvc.perform(post("/api/v1/trips/-1/locations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(locationCreateDto)))
            .andExpect(status().isUnprocessableEntity())
            .andReturn();
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void getLocations_success() throws Exception {
        MvcResult mvcResult = mockMvc.perform(get("/api/v1/trips/-1/locations"))
            .andExpect(status().isOk())
            .andReturn();

        String responseBody = mvcResult.getResponse().getContentAsString();
        Location[] response = objectMapper.readValue(responseBody, Location[].class);

        // Assert correct tree structure
        assertAll("LocationType hierarchy check",
            () -> assertEquals(LocationType.COUNTRY, response[0].getType()),
            () -> assertEquals(LocationType.CITY, response[0].getChildren().getFirst().getType()),
            () -> assertEquals(LocationType.PLACE, response[0].getChildren().getFirst().getChildren().getFirst().getType())
        );

        assertAll("Location content check",
            () -> assertEquals("test", response[0].getCountry()),
            () -> assertEquals("test", response[0].getChildren().getFirst().getCity()),
            () -> assertEquals("test", response[0].getChildren().getFirst().getChildren().getFirst().getFormattedAddress()),
            () -> assertEquals("1", response[0].getChildren().getFirst().getChildren().getFirst().getPostalCode())
        );
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void getLocationsOrphans_success() throws Exception {
        MvcResult mvcResult = mockMvc.perform(get("/api/v1/trips/-3/locations"))
            .andExpect(status().isOk())
            .andReturn();

        String responseBody = mvcResult.getResponse().getContentAsString();
        Location[] response = objectMapper.readValue(responseBody, Location[].class);

        // Assert correct tree structure
        assertEquals(LocationType.COUNTRY, response[0].getType());
        assertEquals(LocationType.PLACE, response[0].getChildren().getFirst().getType());

        Location orphan = response[0].getChildren().getFirst();
        assertAll("Orphan content",
            () -> assertEquals("orphan", orphan.getFormattedAddress()),
            () -> assertEquals("1", orphan.getPostalCode()),
            () -> assertEquals(1, orphan.getLongitude()),
            () -> assertEquals(1, orphan.getLatitude()),
            () -> assertEquals(0, orphan.getChildren().size())
        );
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void deleteLocationPlace_success() throws Exception {
        mockMvc.perform(delete("/api/v1/locations/-3"))
            .andExpect(status().isOk())
            .andReturn();

        MvcResult mvcResult = mockMvc.perform(get("/api/v1/trips/-1/locations"))
            .andExpect(status().isOk())
            .andReturn();

        String responseBody = mvcResult.getResponse().getContentAsString();
        Location[] response = objectMapper.readValue(responseBody, Location[].class);

        assertEquals(LocationType.COUNTRY, response[0].getType());
        assertEquals(LocationType.CITY, response[0].getChildren().getFirst().getType());
        assertTrue(response[0].getChildren().getFirst().getChildren().isEmpty());

        assertEquals("test", response[0].getCountry());
        assertEquals("test", response[0].getChildren().getFirst().getCity());
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")

    public void deleteLocationCountry_success() throws Exception {
        mockMvc.perform(delete("/api/v1/locations/-1"))
            .andExpect(status().isOk())
            .andReturn();

        MvcResult mvcResult = mockMvc.perform(get("/api/v1/trips/-1/locations"))
            .andExpect(status().isOk())
            .andReturn();

        String responseBody = mvcResult.getResponse().getContentAsString();
        assertEquals("[]", responseBody);
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void deleteLocationPlace_automaticallyDeletesCountry_success() throws Exception {
        mockMvc.perform(delete("/api/v1/locations/-6"))
            .andExpect(status().isOk())
            .andReturn();

        MvcResult mvcResult = mockMvc.perform(get("/api/v1/trips/-2/locations"))
            .andExpect(status().isOk())
            .andReturn();

        String responseBody = mvcResult.getResponse().getContentAsString();
        assertEquals("[]", responseBody);
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void updateLocationPlace_success() throws Exception {
        LocalDate startDate = LocalDate.of(2221, 1, 1);
        LocalDate endDate = LocalDate.of(2225, 5, 5);

        LocationUpdateDto locationUpdateDto =
            new LocationUpdateDto("updated", startDate, endDate, 1.0, 1.0, "test", "test", "1", "test", LocationType.PLACE);

        MvcResult mvcResult =
            mockMvc.perform(put("/api/v1/locations/-3")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(locationUpdateDto)))
                .andExpect(status().isOk())
                .andReturn();

        String responseBody = mvcResult.getResponse().getContentAsString();
        Location response = objectMapper.readValue(responseBody, Location.class);

        assertEquals("updated", response.getLocationName());
        assertEquals(startDate, response.getStartDate());
        assertEquals(endDate, response.getEndDate());
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void updateLocationDates_updatesParents_success() throws Exception {
        LocalDate startDate = LocalDate.of(2221, 1, 1);
        LocalDate endDate = LocalDate.of(2225, 5, 5);

        LocationUpdateDto locationUpdateDto =
            new LocationUpdateDto("updated", startDate, endDate, 1.0, 1.0, "test", "test", "1", "test", LocationType.PLACE);

        mockMvc.perform(put("/api/v1/locations/-3")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(locationUpdateDto)))
            .andExpect(status().isOk())
            .andReturn();

        MvcResult mvcResult = mockMvc.perform(get("/api/v1/trips/-1/locations"))
            .andExpect(status().isOk())
            .andReturn();

        String responseBody = mvcResult.getResponse().getContentAsString();
        Location[] response = objectMapper.readValue(responseBody, Location[].class);

        assertAll("Start and end dates hierarchy",
            () -> assertEquals(startDate, response[0].getStartDate()),
            () -> assertEquals(endDate, response[0].getEndDate()),
            () -> assertEquals(startDate, response[0].getChildren().getFirst().getStartDate()),
            () -> assertEquals(endDate, response[0].getChildren().getFirst().getEndDate()),
            () -> assertEquals(startDate, response[0].getChildren().getFirst().getChildren().getFirst().getStartDate()),
            () -> assertEquals(endDate, response[0].getChildren().getFirst().getChildren().getFirst().getEndDate())
        );
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void mergeLocationWithMaxDates_success() throws Exception {
        LocalDate startDate = LocalDate.of(2111, 6, 6);
        LocalDate endDate = LocalDate.of(2333, 5, 5);

        LocationCreateDto locationCreateDto =
            new LocationCreateDto(1, 1, "merge", "merge", "1", "merged", "merged", startDate, endDate, LocationType.PLACE);

        MvcResult mvcResult = mockMvc.perform(post("/api/v1/trips/-4/locations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(locationCreateDto)))
            .andExpect(status().isCreated())
            .andReturn();

        String responseBody = mvcResult.getResponse().getContentAsString();
        assertAll("JSON content",
            () -> assertTrue(responseBody.contains("\"tripId\":-4")),
            () -> assertTrue(responseBody.contains("\"latitude\":1")),
            () -> assertTrue(responseBody.contains("\"longitude\":1")),
            () -> assertTrue(responseBody.contains("\"country\":\"merge\"")),
            () -> assertTrue(responseBody.contains("\"city\":\"merge\"")),
            () -> assertTrue(responseBody.contains("\"postalCode\":\"1\"")),
            () -> assertTrue(responseBody.contains("\"formattedAddress\":\"merged\"")),
            () -> assertTrue(responseBody.contains("\"locationName\":\"merged\"")),
            () -> assertTrue(responseBody.contains("\"startDate\":\"2111-06-06\"")),
            () -> assertTrue(responseBody.contains("\"endDate\":\"2333-05-05\"")),
            () -> assertTrue(responseBody.contains("\"type\":\"PLACE\""))
        );

        mvcResult = mockMvc.perform(get("/api/v1/trips/-4/locations"))
            .andExpect(status().isOk())
            .andReturn();

        String responseBody2 = mvcResult.getResponse().getContentAsString();
        Location[] response = objectMapper.readValue(responseBody2, Location[].class);

        // Assert correct tree structure
        assertAll("LocationType hierarchy",
            () -> assertEquals(LocationType.COUNTRY, response[0].getType()),
            () -> assertEquals(LocationType.CITY, response[0].getChildren().getFirst().getType()),
            () -> assertEquals(3, response[0].getChildren().getFirst().getChildren().size()),
            () -> assertEquals(LocationType.PLACE, response[0].getChildren().getFirst().getChildren().getFirst().getType())
        );

        // Assert merging works correct
        assertAll("Merging",
            () -> assertEquals("merge", response[0].getCountry()),
            () -> assertEquals("merge", response[0].getChildren().getFirst().getCity()),
            () -> assertEquals("merged", response[0].getChildren().getFirst().getChildren().get(0).getFormattedAddress()),
            () -> assertEquals("merge1", response[0].getChildren().getFirst().getChildren().get(1).getFormattedAddress()),
            () -> assertEquals("merge2", response[0].getChildren().getFirst().getChildren().get(2).getFormattedAddress())
        );

        // Assert dates are correct
        assertAll("Dates",
            () -> assertEquals(startDate, response[0].getStartDate()),
            () -> assertEquals(endDate, response[0].getEndDate()),
            () -> assertEquals(startDate, response[0].getChildren().getFirst().getStartDate()),
            () -> assertEquals(endDate, response[0].getChildren().getFirst().getEndDate())
        );
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void mergeLocationPlaceOnCreate_success() throws Exception {
        LocalDate startDate = LocalDate.of(2221, 6, 6);
        LocalDate endDate = LocalDate.of(2223, 5, 5);

        LocationCreateDto locationCreateDto =
            new LocationCreateDto(1, 1, "merge", "merge", "1", "merged", "merged", startDate, endDate, LocationType.PLACE);

        MvcResult mvcResult = mockMvc.perform(post("/api/v1/trips/-4/locations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(locationCreateDto)))
            .andExpect(status().isCreated())
            .andReturn();

        String responseBody = mvcResult.getResponse().getContentAsString();
        Location responseLocation = objectMapper.readValue(responseBody, Location.class);
        assertAll("JSON content",
            () -> assertEquals(1, responseLocation.getLatitude()),
            () -> assertEquals(1, responseLocation.getLongitude()),
            () -> assertEquals("merge", responseLocation.getCountry()),
            () -> assertEquals("merge", responseLocation.getCity()),
            () -> assertEquals("1", responseLocation.getPostalCode()),
            () -> assertEquals("merged", responseLocation.getFormattedAddress()),
            () -> assertEquals("merged", responseLocation.getLocationName()),
            () -> assertEquals(startDate, responseLocation.getStartDate()),
            () -> assertEquals(endDate, responseLocation.getEndDate()),
            () -> assertEquals(LocationType.PLACE, responseLocation.getType())
        );

        mvcResult = mockMvc.perform(get("/api/v1/trips/-4/locations"))
            .andExpect(status().isOk())
            .andReturn();

        responseBody = mvcResult.getResponse().getContentAsString();
        Location[] response = objectMapper.readValue(responseBody, Location[].class);

        assertAll("LocationType hierarchy",
            () -> assertEquals(LocationType.COUNTRY, response[0].getType()),
            () -> assertEquals(LocationType.CITY, response[0].getChildren().getFirst().getType()),
            () -> assertEquals(3, response[0].getChildren().getFirst().getChildren().size()),
            () -> assertEquals(LocationType.PLACE, response[0].getChildren().getFirst().getChildren().getFirst().getType())
        );

        assertAll("Merging",
            () -> assertEquals("merge", response[0].getCountry()),
            () -> assertEquals("merge", response[0].getChildren().getFirst().getCity()),
            () -> assertEquals("merged", response[0].getChildren().getFirst().getChildren().get(1).getFormattedAddress()),
            () -> assertEquals("merge2", response[0].getChildren().getFirst().getChildren().get(2).getFormattedAddress()),
            () -> assertEquals("merge1", response[0].getChildren().getFirst().getChildren().get(0).getFormattedAddress())
        );

        LocalDate mergedStartDate = LocalDate.of(2221, 1, 1);
        LocalDate mergedEndDate = LocalDate.of(2224, 4, 4);

        assertAll("Dates",
            () -> assertEquals(mergedStartDate, response[0].getStartDate()),
            () -> assertEquals(mergedEndDate, response[0].getEndDate()),
            () -> assertEquals(mergedStartDate, response[0].getChildren().getFirst().getStartDate()),
            () -> assertEquals(mergedEndDate, response[0].getChildren().getFirst().getEndDate())
        );

        // Assert notes have been merged correctly
        mvcResult = mockMvc.perform(get("/api/v1/locations/" + response[0].getId() + "/note"))
            .andExpect(status().isOk())
            .andReturn();
        responseBody = mvcResult.getResponse().getContentAsString();
        assertTrue(responseBody.contains("\"content\":\"This country note should be merged 2" + DELIMITER + "This country note should be merged 1\""));

        mvcResult = mockMvc.perform(get("/api/v1/locations/" + response[0].getChildren().getFirst().getId() + "/note"))
            .andExpect(status().isOk())
            .andReturn();
        responseBody = mvcResult.getResponse().getContentAsString();
        assertTrue(responseBody.contains("\"content\":\"This city note should be merged 2" + DELIMITER + "This city note should be merged 1\""));
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void mergeLocationCityOnCreate_success() throws Exception {
        LocalDate startDate = LocalDate.of(2221, 6, 6);
        LocalDate endDate = LocalDate.of(2223, 5, 5);

        LocationCreateDto locationCreateDto =
            new LocationCreateDto(1, 1, "merge", "mergedCity", "1", null, null, startDate, endDate, LocationType.CITY);

        MvcResult mvcResult = mockMvc.perform(post("/api/v1/trips/-4/locations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(locationCreateDto)))
            .andExpect(status().isCreated())
            .andReturn();

        String responseBody = mvcResult.getResponse().getContentAsString();
        assertAll("JSON content",
            () -> assertTrue(responseBody.contains("\"tripId\":-4")),
            () -> assertTrue(responseBody.contains("\"latitude\":1")),
            () -> assertTrue(responseBody.contains("\"longitude\":1")),
            () -> assertTrue(responseBody.contains("\"country\":\"merge\"")),
            () -> assertTrue(responseBody.contains("\"city\":\"mergedCity\"")),
            () -> assertTrue(responseBody.contains("\"postalCode\":\"1\"")),
            () -> assertTrue(responseBody.contains("\"startDate\":\"2221-06-06\"")),
            () -> assertTrue(responseBody.contains("\"endDate\":\"2223-05-05\"")),
            () -> assertTrue(responseBody.contains("\"type\":\"CITY\""))
        );

        mvcResult = mockMvc.perform(get("/api/v1/trips/-4/locations"))
            .andExpect(status().isOk())
            .andReturn();

        String responseBody2 = mvcResult.getResponse().getContentAsString();
        Location[] response = objectMapper.readValue(responseBody2, Location[].class);

        // Assert correct tree structure
        assertAll("LocationType hierarchy",
            () -> assertEquals(LocationType.COUNTRY, response[0].getType()),
            () -> assertEquals(3, response[0].getChildren().size()),
            () -> assertEquals(LocationType.CITY, response[0].getChildren().getFirst().getType()),
            () -> assertEquals(LocationType.PLACE, response[0].getChildren().getLast().getChildren().getFirst().getType())
        );

        // Assert merging works correct
        assertAll("Merging",
            () -> assertEquals("merge", response[0].getCountry()),
            () -> assertEquals("mergedCity", response[0].getChildren().get(1).getCity()),
            () -> assertEquals("merge", response[0].getChildren().get(0).getCity()),
            () -> assertEquals("merge", response[0].getChildren().get(2).getCity()),
            () -> assertEquals("merge2", response[0].getChildren().get(2).getChildren().getFirst().getFormattedAddress()),
            () -> assertEquals("merge1", response[0].getChildren().get(0).getChildren().getFirst().getFormattedAddress())
        );

        // Assert dates are correct
        LocalDate mergedStartDate = LocalDate.of(2221, 1, 1);
        LocalDate mergedEndDate = LocalDate.of(2224, 4, 4);
        assertEquals(mergedStartDate, response[0].getStartDate());
        assertEquals(mergedEndDate, response[0].getEndDate());
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void mergeLocationPlaceOnUpdate_success() throws Exception {
        LocalDate startDate = LocalDate.of(2221, 6, 6);
        LocalDate endDate = LocalDate.of(2223, 5, 5);

        LocationUpdateDto locationUpdateDto =
            new LocationUpdateDto("updatemerged", startDate, endDate, 1, 1, "merge", "merge", "1", "updatemerged", LocationType.PLACE);

        MvcResult mvcResult = mockMvc.perform(put("/api/v1/locations/-12")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(locationUpdateDto)))
            .andExpect(status().isOk())
            .andReturn();

        String responseBody = mvcResult.getResponse().getContentAsString();
        Location responseLocation = objectMapper.readValue(responseBody, Location.class);
        assertAll("JSON content",
            () -> assertEquals(1, responseLocation.getLatitude()),
            () -> assertEquals(1, responseLocation.getLongitude()),
            () -> assertEquals("merge", responseLocation.getCountry()),
            () -> assertEquals("merge", responseLocation.getCity()),
            () -> assertEquals("1", responseLocation.getPostalCode()),
            () -> assertEquals("updatemerged", responseLocation.getFormattedAddress()),
            () -> assertEquals("updatemerged", responseLocation.getLocationName()),
            () -> assertEquals(startDate, responseLocation.getStartDate()),
            () -> assertEquals(endDate, responseLocation.getEndDate()),
            () -> assertEquals(LocationType.PLACE, responseLocation.getType())
        );

        mvcResult = mockMvc.perform(get("/api/v1/trips/-4/locations"))
            .andExpect(status().isOk())
            .andReturn();

        responseBody = mvcResult.getResponse().getContentAsString();
        Location[] response = objectMapper.readValue(responseBody, Location[].class);

        assertAll("LocationType hierarchy",
            () -> assertEquals(LocationType.COUNTRY, response[0].getType()),
            () -> assertEquals(1, response[0].getChildren().size()),
            () -> assertEquals(LocationType.CITY, response[0].getChildren().getFirst().getType()),
            () -> assertEquals(2, response[0].getChildren().getFirst().getChildren().size()),
            () -> assertEquals(LocationType.PLACE, response[0].getChildren().getFirst().getChildren().getFirst().getType())
        );

        assertAll("Merging",
            () -> assertEquals("merge", response[0].getCountry()),
            () -> assertEquals("merge", response[0].getChildren().getFirst().getCity()),
            () -> assertEquals("updatemerged", response[0].getChildren().getFirst().getChildren().get(1).getFormattedAddress()),
            () -> assertEquals("merge1", response[0].getChildren().getFirst().getChildren().get(0).getFormattedAddress())
        );

        LocalDate mergedStartDate = LocalDate.of(2221, 1, 1);
        LocalDate mergedEndDate = LocalDate.of(2224, 4, 4);

        assertAll("Dates",
            () -> assertEquals(mergedStartDate, response[0].getStartDate()),
            () -> assertEquals(mergedEndDate, response[0].getEndDate()),
            () -> assertEquals(mergedStartDate, response[0].getChildren().getFirst().getStartDate()),
            () -> assertEquals(mergedEndDate, response[0].getChildren().getFirst().getEndDate())
        );

        // Assert notes have been merged correctly
        mvcResult = mockMvc.perform(get("/api/v1/locations/" + response[0].getId() + "/note"))
            .andExpect(status().isOk())
            .andReturn();
        responseBody = mvcResult.getResponse().getContentAsString();
        assertTrue(responseBody.contains("\"content\":\"This country note should be merged 2" + DELIMITER + "This country note should be merged 1\""));

        mvcResult = mockMvc.perform(get("/api/v1/locations/" + response[0].getChildren().getFirst().getId() + "/note"))
            .andExpect(status().isOk())
            .andReturn();
        responseBody = mvcResult.getResponse().getContentAsString();
        System.out.println(response[0].getChildren().getFirst());
        System.out.println(responseBody);
        assertTrue(responseBody.contains("\"content\":\"This city note should be merged 2" + DELIMITER + "This city note should be merged 1\""));
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void mergeLocationCityOnUpdate_success() throws Exception {
        LocalDate startDate = LocalDate.of(2221, 6, 6);
        LocalDate endDate = LocalDate.of(2223, 5, 5);

        LocationUpdateDto locationUpdateDto =
            new LocationUpdateDto("updatemerged", startDate, endDate, 1, 1, "merge", "merge", "1", "updatemerged", LocationType.CITY);

        MvcResult mvcResult = mockMvc.perform(put("/api/v1/locations/-11")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(locationUpdateDto)))
            .andExpect(status().isOk())
            .andReturn();

        String responseBody = mvcResult.getResponse().getContentAsString();
        Location responseLocation = objectMapper.readValue(responseBody, Location.class);
        assertAll("JSON content",
            () -> assertEquals(1, responseLocation.getLatitude()),
            () -> assertEquals(1, responseLocation.getLongitude()),
            () -> assertEquals("merge", responseLocation.getCountry()),
            () -> assertEquals("merge", responseLocation.getCity()),
            () -> assertEquals("1", responseLocation.getPostalCode()),
            () -> assertEquals("updatemerged", responseLocation.getFormattedAddress()),
            () -> assertEquals("updatemerged", responseLocation.getLocationName()),
            () -> assertEquals(startDate, responseLocation.getStartDate()),
            () -> assertEquals(endDate, responseLocation.getEndDate()),
            () -> assertEquals(LocationType.CITY, responseLocation.getType())
        );

        mvcResult = mockMvc.perform(get("/api/v1/trips/-4/locations"))
            .andExpect(status().isOk())
            .andReturn();

        responseBody = mvcResult.getResponse().getContentAsString();
        Location[] response = objectMapper.readValue(responseBody, Location[].class);

        assertAll("LocationType hierarchy",
            () -> assertEquals(LocationType.COUNTRY, response[0].getType()),
            () -> assertEquals(1, response[0].getChildren().size()),
            () -> assertEquals(LocationType.CITY, response[0].getChildren().getFirst().getType()),
            () -> assertEquals(2, response[0].getChildren().getFirst().getChildren().size()),
            () -> assertEquals(LocationType.PLACE, response[0].getChildren().getFirst().getChildren().get(0).getType()),
            () -> assertEquals(LocationType.PLACE, response[0].getChildren().getFirst().getChildren().get(1).getType())
        );

        assertAll("Merging",
            () -> assertEquals("merge", response[0].getCountry()),
            () -> assertEquals("merge", response[0].getChildren().getFirst().getCity()),
            () -> assertEquals("merge1", response[0].getChildren().getFirst().getChildren().get(0).getFormattedAddress()),
            () -> assertEquals("merge2", response[0].getChildren().getFirst().getChildren().get(1).getFormattedAddress())
        );

        LocalDate mergedStartDate = LocalDate.of(2221, 1, 1);
        LocalDate mergedEndDate = LocalDate.of(2224, 4, 4);

        assertAll("Dates",
            () -> assertEquals(mergedStartDate, response[0].getStartDate()),
            () -> assertEquals(mergedEndDate, response[0].getEndDate())
        );
    }

    @Test
    @WithMockUser(roles = "USER", username = "test1@test.test")
    public void mergeLocationCountryOnUpdate_success() throws Exception {
        LocalDate startDate = LocalDate.of(2221, 6, 6);
        LocalDate endDate = LocalDate.of(2223, 5, 5);

        LocationUpdateDto locationUpdateDto =
            new LocationUpdateDto("updatemerged", startDate, endDate, 1, 1, "merge", "merge", "1", "updatemerged", LocationType.COUNTRY);

        MvcResult mvcResult = mockMvc.perform(put("/api/v1/locations/-10")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(locationUpdateDto)))
            .andExpect(status().isOk())
            .andReturn();

        String responseBody = mvcResult.getResponse().getContentAsString();
        Location responseLocation = objectMapper.readValue(responseBody, Location.class);
        assertAll("JSON content",
            () -> assertEquals(1, responseLocation.getLatitude()),
            () -> assertEquals(1, responseLocation.getLongitude()),
            () -> assertEquals("merge", responseLocation.getCountry()),
            () -> assertEquals("merge", responseLocation.getCity()),
            () -> assertEquals("1", responseLocation.getPostalCode()),
            () -> assertEquals("updatemerged", responseLocation.getFormattedAddress()),
            () -> assertEquals("updatemerged", responseLocation.getLocationName()),
            () -> assertEquals(startDate, responseLocation.getStartDate()),
            () -> assertEquals(endDate, responseLocation.getEndDate()),
            () -> assertEquals(LocationType.COUNTRY, responseLocation.getType())
        );

        mvcResult = mockMvc.perform(get("/api/v1/trips/-4/locations"))
            .andExpect(status().isOk())
            .andReturn();

        responseBody = mvcResult.getResponse().getContentAsString();
        Location[] response = objectMapper.readValue(responseBody, Location[].class);

        assertAll("LocationType hierarchy",
            () -> assertEquals(LocationType.COUNTRY, response[0].getType()),
            () -> assertEquals(2, response[0].getChildren().size()),
            () -> assertEquals(LocationType.CITY, response[0].getChildren().getFirst().getType()),
            () -> assertEquals(1, response[0].getChildren().getFirst().getChildren().size()),
            () -> assertEquals(1, response[0].getChildren().get(1).getChildren().size()),
            () -> assertEquals(LocationType.PLACE, response[0].getChildren().getFirst().getChildren().getFirst().getType()),
            () -> assertEquals(LocationType.PLACE, response[0].getChildren().get(1).getChildren().getFirst().getType())
        );

        assertAll("Merging",
            () -> assertEquals("merge", response[0].getCountry()),
            () -> assertEquals("merge", response[0].getChildren().getFirst().getCity()),
            () -> assertEquals("merge", response[0].getChildren().get(1).getCity()),
            () -> assertEquals("merge1", response[0].getChildren().getFirst().getChildren().getFirst().getFormattedAddress()),
            () -> assertEquals("merge2", response[0].getChildren().get(1).getChildren().getFirst().getFormattedAddress())
        );

        LocalDate mergedStartDate = LocalDate.of(2221, 1, 1);
        LocalDate mergedEndDate = LocalDate.of(2223, 5, 5);

        assertAll("Dates",
            () -> assertEquals(mergedStartDate, response[0].getStartDate()),
            () -> assertEquals(mergedEndDate, response[0].getEndDate())
        );
    }
}
