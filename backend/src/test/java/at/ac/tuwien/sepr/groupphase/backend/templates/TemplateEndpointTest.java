package at.ac.tuwien.sepr.groupphase.backend.templates;

import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@AutoConfigureMockMvc
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles({"test", "generateData"})
public class TemplateEndpointTest {
    /*
    THIS TEMPLATE IS USED FOR TESTING ENDPOINTS, EITHER WITH MOCKED
    SERVICES (which is not often the case) OR AS INTEGRATION TESTS

    MockMvc is autowired into the class
    @Autowired
    private MockMvc mockMvc;

    This is used if the service should be mocked, otherwise
    no declaration is needed
    @MockBean
    private UserService userService;

    @Test
    public void testGetUserByName() throws Exception {

        Used for the mocked service
        Mockito.when(userService.getUserByName("Alice")).thenReturn(user);

        Here a request to the Endpoint-API is performed
        mockMvc.perform(get("/api/users/Alice").header(securityProperties.getAuthHeader(), jwtTokenizer.getAuthToken(ADMIN_USER, ADMIN_ROLES)))
            .andDo(print())
            .andReturn();
        MockHttpServletResponse response = mvcResult.getResponse();

        assertEquals(HttpStatus.OK.value(), response.getStatus());
        assertEquals(MediaType.APPLICATION_JSON_VALUE, response.getContentType());


        Here the response is read and converted into Dtos
        List<SimpleMessageDto> simpleMessageDtos = Arrays.asList(objectMapper.readValue(response.getContentAsString(),
            SimpleMessageDto[].class));

        assertEquals(1, simpleMessageDtos.size());
        SimpleMessageDto simpleMessageDto = simpleMessageDtos.get(0);
        assertAll(
            () -> assertEquals(message.getId(), simpleMessageDto.getId()),
            () -> assertEquals(TEST_NEWS_TITLE, simpleMessageDto.getTitle()),
            () -> assertEquals(TEST_NEWS_SUMMARY, simpleMessageDto.getSummary()),
            () -> assertEquals(TEST_NEWS_PUBLISHED_AT, simpleMessageDto.getPublishedAt())
        );
    }
     */
}
