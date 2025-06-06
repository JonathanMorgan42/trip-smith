package at.ac.tuwien.sepr.groupphase.backend.integrationtest;

import net.minidev.json.JSONObject;
import net.minidev.json.JSONValue;
import net.minidev.json.parser.JSONParser;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.HashMap;
import java.util.Map;


public class IntegrationTestUtils {
    private static int counter = 0;

    public static String register(int port, TestRestTemplate restTemplate) {
        counter++;
        Map<String, String> loginBody = Map.of(
            "email", ("test@" + counter + "test.test"),
            "password", "!Test123",
            "name", "test"
        );

        System.out.println(counter);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, String>> request = new HttpEntity<>(loginBody, headers);

        ResponseEntity<String> response = restTemplate.postForEntity(
            "http://localhost:" + port + "/api/v1/user/register",
            request,
            String.class
        );

        Map<String, String> map = new HashMap<>();
        JSONValue.parse(response.getBody(), map);

        return map.get("token");
    }
}
