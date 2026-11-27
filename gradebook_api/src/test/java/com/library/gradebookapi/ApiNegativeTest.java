package com.library.gradebookapi;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ApiNegativeTest {

    private final HttpClient client = HttpClient.newHttpClient();
    private final String baseUrl = "http://localhost:8080";

    @BeforeEach
    void setUp() throws Exception {
        // We can reset the DB by hitting a known endpoint, or just use unique IDs for each test.
        // To be perfectly safe without @Autowired, we'll just rely on unique IDs.
    }

    private HttpResponse<String> sendPost(String path, String jsonBody) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> sendGet(String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path))
                .GET()
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

   
    @Test
    void testN3_CreateStudentMissingName_Returns400() throws Exception {
        HttpResponse<String> response = sendPost("/students", "{\"studentId\":\"STU-N3\"}");
        assertEquals(400, response.statusCode());
        assertTrue(response.body().contains("name is required"));
    }

    @Test
    void testN4_AddScoreWrongType_Returns400() throws Exception {
        sendPost("/students", "{\"studentId\":\"STU-N4\",\"name\":\"Test\"}");
        HttpResponse<String> response = sendPost("/students/STU-N4/scores", "{\"score\":\"Ninety\"}");
        assertEquals(400, response.statusCode());
        assertTrue(response.body().contains("score must be a number"));
    }

      
    @ParameterizedTest
    @CsvSource({"59, F", "60, D", "69, D", "70, C", "79, C", "80, B", "89, B", "90, A", "100, A"})
    void testN9_GradeBoundaries(double score, String expectedGrade) throws Exception {
        String id = "STU-N9-" + score;
        sendPost("/students", "{\"studentId\":\"" + id + "\",\"name\":\"Grades\"}");
        sendPost("/students/" + id + "/scores", "{\"score\":" + score + "}");
        
        HttpResponse<String> response = sendGet("/students/" + id + "/grade");
        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("\"grade\":\"" + expectedGrade + "\""));
    }
}