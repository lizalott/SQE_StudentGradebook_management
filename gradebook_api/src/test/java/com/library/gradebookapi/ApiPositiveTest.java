package com.library.gradebookapi;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ApiPositiveTest {

    private final HttpClient client = HttpClient.newHttpClient();
    private final String baseUrl = "http://localhost:8080";

    @BeforeEach
    void setUp() {
        // We use unique IDs for each test, so we don't need to reset the database.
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
    void testCreateStudent_Success() throws Exception {
        HttpResponse<String> response = sendPost("/students", "{\"studentId\":\"POS-100\",\"name\":\"Alice\"}");
        
        assertEquals(201, response.statusCode());
        assertTrue(response.body().contains("\"studentId\":\"POS-100\""));
        assertTrue(response.body().contains("\"name\":\"Alice\""));
        assertTrue(response.body().contains("\"assessmentScores\":[]"));
    }

    @Test
    void testGetAllStudents_Success() throws Exception {
        sendPost("/students", "{\"studentId\":\"POS-101\",\"name\":\"Bob\"}");
        sendPost("/students", "{\"studentId\":\"POS-102\",\"name\":\"Charlie\"}");

        HttpResponse<String> response = sendGet("/students");
        
        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("POS-101"));
        assertTrue(response.body().contains("POS-102"));
    }

    @Test
    void testGetSingleStudent_Success() throws Exception {
        sendPost("/students", "{\"studentId\":\"POS-103\",\"name\":\"David\"}");

        HttpResponse<String> response = sendGet("/students/POS-103");
        
        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("\"studentId\":\"POS-103\""));
        assertTrue(response.body().contains("\"name\":\"David\""));
    }

    @Test
    void testAddScore_Success() throws Exception {
        sendPost("/students", "{\"studentId\":\"POS-104\",\"name\":\"Eve\"}");

        HttpResponse<String> response = sendPost("/students/POS-104/scores", "{\"score\":95.5}");
        
        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("95.5"));
    }

    @Test
    void testGetAverage_Success() throws Exception {
        sendPost("/students", "{\"studentId\":\"POS-105\",\"name\":\"Frank\"}");
        sendPost("/students/POS-105/scores", "{\"score\":80.0}");
        sendPost("/students/POS-105/scores", "{\"score\":90.0}");

        HttpResponse<String> response = sendGet("/students/POS-105/average");
        
        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("\"average\":85.0"));
    }
}