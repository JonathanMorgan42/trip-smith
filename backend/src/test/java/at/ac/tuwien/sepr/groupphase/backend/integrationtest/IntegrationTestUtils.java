package at.ac.tuwien.sepr.groupphase.backend.integrationtest;

import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.Map;

public class IntegrationTestUtils {
    public static String register(int port, TestRestTemplate restTemplate) {
        Map<String, String> loginBody = Map.of(
            "email", "test@test.test",
            "password", "!Test123",
            "name", "test"
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, String>> request = new HttpEntity<>(loginBody, headers);

        ResponseEntity<String> response = restTemplate.postForEntity(
            "http://localhost:" + port + "/api/v1/user/register",
            request,
            String.class
        );
        return response.getBody();
    }
}
