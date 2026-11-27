package com.library.gradebookapi;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ApiSchemaTest {

    private final HttpClient client = HttpClient.newHttpClient();
    private final String baseUrl = "http://localhost:8080";

    @Test
    void studentListMatchesSchema() throws Exception {
        // 1. Setup: Add a student
        HttpRequest setupRequest = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/students"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("{\"studentId\":\"SCH-001\",\"name\":\"Schema Test\"}"))
                .build();
        client.send(setupRequest, HttpResponse.BodyHandlers.ofString());

        // 2. Get the list of students
        HttpRequest getRequest = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/students"))
                .GET()
                .build();
        HttpResponse<String> response = client.send(getRequest, HttpResponse.BodyHandlers.ofString());
        
        assertEquals(200, response.statusCode());

        // 3. Load the schema file
        InputStream schemaStream = getClass().getClassLoader().getResourceAsStream("schemas/student-list.schema.json");
        ObjectMapper mapper = new ObjectMapper();
        JsonNode schemaNode = mapper.readTree(schemaStream);
        
        // 4. Validate the response body against the schema
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V4);
        JsonSchema schema = factory.getSchema(schemaNode);
        
        JsonNode responseJson = mapper.readTree(response.body());
        Set<ValidationMessage> errors = schema.validate(responseJson);

        // 5. Assert there are no schema violations
        assertTrue(errors.isEmpty(), "Schema validation failed: " + errors);
    }
}