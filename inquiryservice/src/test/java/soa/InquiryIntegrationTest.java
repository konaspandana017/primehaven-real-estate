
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

import soa.service.InquiryService;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@Transactional
class InquiryIntegrationTest {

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
                    InquiryService.PropertyResponse.class))
                    .thenReturn(
                            new InquiryService.PropertyResponse(
                                    1L,
                                    "Luxury Villa",
                                    "Villa",
                                    "AVAILABLE"));

            return client;
        }
    }

    // 1. Add inquiry successfully
    @Test
    void testAddInquiry() throws Exception {

        String inquiryJson = """
            {
                "userId": 1,
                "propertyId": 1,
                "message": "I am interested in this property"
            }
            """;

        mockMvc.perform(post("/inquiries")
                .header("Authorization", "Bearer test-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(inquiryJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.inquiryId").exists())
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.propertyId").value(1))
                .andExpect(jsonPath("$.status").value("OPEN"));
    }

    // 2. Get all inquiries
    @Test
    void testGetAllInquiries() throws Exception {

        mockMvc.perform(get("/inquiries"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON));
    }

    // 3. Get inquiry by ID
    @Test
    void testGetInquiryById() throws Exception {

        String inquiryJson = """
            {
                "userId": 2,
                "propertyId": 1,
                "message": "Interested in apartment"
            }
            """;

        String response = mockMvc.perform(post("/inquiries")
                .header("Authorization", "Bearer test-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(inquiryJson))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long id = com.fasterxml.jackson.databind.json.JsonMapper
                .builder()
                .build()
                .readTree(response)
                .get("inquiryId")
                .asLong();

        mockMvc.perform(get("/inquiries/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message")
                        .value("Interested in apartment"));
    }

    // 4. Inquiry not found
    @Test
    void testGetInquiryNotFound() throws Exception {

        mockMvc.perform(get("/inquiries/999999"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Inquiry not found"));
    }

    // 5. Update inquiry
    @Test
    void testUpdateInquiry() throws Exception {

        String inquiryJson = """
            {
                "userId": 3,
                "propertyId": 1,
                "message": "Initial inquiry"
            }
            """;

        String response = mockMvc.perform(post("/inquiries")
                .header("Authorization", "Bearer test-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(inquiryJson))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long id = com.fasterxml.jackson.databind.json.JsonMapper
                .builder()
                .build()
                .readTree(response)
                .get("inquiryId")
                .asLong();

        String updateJson = """
            {
                "userId": 3,
                "propertyId": 1,
                "message": "Updated inquiry",
                "status": "CLOSED"
            }
            """;

        mockMvc.perform(put("/inquiries/" + id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message")
                        .value("Updated inquiry"))
                .andExpect(jsonPath("$.status").value("CLOSED"));
    }

    // 6. Update nonexistent inquiry
    @Test
    void testUpdateInquiryNotFound() throws Exception {

        String updateJson = """
            {
                "userId": 1,
                "propertyId": 1,
                "message": "Updated message",
                "status": "CLOSED"
            }
            """;

        mockMvc.perform(put("/inquiries/999999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(updateJson))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Inquiry not found"));
    }

    // 7. Delete inquiry
    @Test
    void testDeleteInquiry() throws Exception {

        String inquiryJson = """
            {
                "userId": 4,
                "propertyId": 1,
                "message": "Delete test inquiry"
            }
            """;

        String response = mockMvc.perform(post("/inquiries")
                .header("Authorization", "Bearer test-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(inquiryJson))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long id = com.fasterxml.jackson.databind.json.JsonMapper
                .builder()
                .build()
                .readTree(response)
                .get("inquiryId")
                .asLong();

        mockMvc.perform(delete("/inquiries/" + id))
                .andExpect(status().isOk())
                .andExpect(content().string(
                        "Inquiry deleted successfully"));

        mockMvc.perform(get("/inquiries/" + id))
                .andExpect(status().isNotFound());
    }

    // 8. Delete nonexistent inquiry
    @Test
    void testDeleteInquiryNotFound() throws Exception {

        mockMvc.perform(delete("/inquiries/999999"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Inquiry not found"));
    }
}
