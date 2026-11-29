
package soa;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import soa.service.VisitService;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@Transactional
class VisitIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    // Mock external Property Service
    @TestConfiguration
    static class TestConfig {

        @SuppressWarnings("rawtypes")
        @Bean
        @Primary
        RestClient testRestClient() {

            RestClient client = mock(RestClient.class);

            RestClient.RequestHeadersUriSpec uriSpec =
                    mock(RestClient.RequestHeadersUriSpec.class);

            RestClient.RequestHeadersSpec headersSpec =
                    mock(RestClient.RequestHeadersSpec.class);

            RestClient.ResponseSpec responseSpec =
                    mock(RestClient.ResponseSpec.class);

            when(client.get()).thenReturn(uriSpec);

            when(uriSpec.uri(anyString()))
                    .thenReturn(headersSpec);

            when(headersSpec.header(
                    eq("Authorization"), anyString()))
                    .thenReturn(headersSpec);

            when(headersSpec.retrieve())
                    .thenReturn(responseSpec);

            when(responseSpec.body(
                    VisitService.PropertyResponse.class))
                    .thenReturn(
                            new VisitService.PropertyResponse(
                                    1L,
                                    "Luxury Villa",
                                    "Villa",
                                    "AVAILABLE"));

            return client;
        }
    }

    // Helper method to extract generated ID
    private Long extractId(String response) throws Exception {

        return com.fasterxml.jackson.databind.json.JsonMapper
                .builder()
                .build()
                .readTree(response)
                .get("visitId")
                .asLong();
    }

    // 1. Add visit successfully
    @Test
    void testAddVisit() throws Exception {

        String visitJson = """
            {
                "propertyId": 1,
                "userId": 10,
                "visitDate": "2026-11-05"
            }
            """;

        mockMvc.perform(post("/visits")
                .header("Authorization", "Bearer test-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(visitJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.visitId").exists())
                .andExpect(jsonPath("$.propertyId").value(1))
                .andExpect(jsonPath("$.userId").value(10))
                .andExpect(jsonPath("$.status").value("SCHEDULED"));
    }

    // 2. Get all visits
    @Test
    void testGetAllVisits() throws Exception {

        mockMvc.perform(get("/visits"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON));
    }

    // 3. Get visit by ID
    @Test
    void testGetVisitById() throws Exception {

        String visitJson = """
            {
                "propertyId": 2,
                "userId": 20,
                "visitDate": "2026-11-06"
            }
            """;

        String response = mockMvc.perform(post("/visits")
                .header("Authorization", "Bearer test-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(visitJson))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long id = extractId(response);

        mockMvc.perform(get("/visits/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.visitId").value(id))
                .andExpect(jsonPath("$.userId").value(20));
    }

    // 4. Update visit
    @Test
    void testUpdateVisit() throws Exception {

        String visitJson = """
            {
                "propertyId": 3,
                "userId": 30,
                "visitDate": "2026-11-07"
            }
            """;

        String response = mockMvc.perform(post("/visits")
                .header("Authorization", "Bearer test-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(visitJson))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long id = extractId(response);

        String updateJson = """
            {
                "propertyId": 4,
                "userId": 30,
                "visitDate": "2026-11-08",
                "status": "SCHEDULED"
            }
            """;

        mockMvc.perform(put("/visits/" + id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.propertyId").value(4))
                .andExpect(jsonPath("$.visitDate").value("2026-11-08"));
    }

    // 5. Cancel scheduled visit
    @Test
    void testCancelVisit() throws Exception {

        String visitJson = """
            {
                "propertyId": 5,
                "userId": 40,
                "visitDate": "2026-11-09"
            }
            """;

        String response = mockMvc.perform(post("/visits")
                .header("Authorization", "Bearer test-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(visitJson))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long id = extractId(response);

        mockMvc.perform(put("/visits/" + id + "/cancel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    // 6. Cancel nonexistent visit
    @Test
    void testCancelVisitNotFound() throws Exception {

        mockMvc.perform(put("/visits/999999/cancel"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(
                        "Visit does not exist or is already cancelled"));
    }

    // 7. Reject duplicate scheduled visit
    @Test
    void testDuplicateVisit() throws Exception {

        String visitJson = """
            {
                "propertyId": 6,
                "userId": 50,
                "visitDate": "2026-11-10"
            }
            """;

        mockMvc.perform(post("/visits")
                .header("Authorization", "Bearer test-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(visitJson))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/visits")
                .header("Authorization", "Bearer test-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(visitJson))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(
                        "A visit is already scheduled for this property, user and date"));
    }

    // 8. Delete visit
    @Test
    void testDeleteVisit() throws Exception {

        String visitJson = """
            {
                "propertyId": 7,
                "userId": 60,
                "visitDate": "2026-11-11"
            }
            """;

        String response = mockMvc.perform(post("/visits")
                .header("Authorization", "Bearer test-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(visitJson))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long id = extractId(response);

        mockMvc.perform(delete("/visits/" + id))
                .andExpect(status().isOk())
                .andExpect(content().string(
                        "Visit deleted successfully"));

        mockMvc.perform(get("/visits/" + id))
                .andExpect(status().isOk())
                .andExpect(content().string(""));
    }
}
