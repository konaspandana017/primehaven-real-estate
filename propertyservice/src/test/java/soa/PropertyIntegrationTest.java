package soa;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@Transactional
class PropertyIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    // 1. Test adding a property
    @Test
    void testAddProperty() throws Exception {

        String propertyJson = """
            {
                "title": "Luxury Villa",
                "propertyType": "Villa",
                "listingType": "SALE",
                "address": "MG Road",
                "city": "Vijayawada",
                "state": "Andhra Pradesh",
                "pincode": "520001",
                "price": 8500000,
                "areaSqft": 2400,
                "bedrooms": 4,
                "bathrooms": 3,
                "description": "Luxury villa",
                "agentId": 1
            }
            """;

        mockMvc.perform(post("/properties")
                .contentType(MediaType.APPLICATION_JSON)
                .content(propertyJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.propertyId").exists())
                .andExpect(jsonPath("$.title").value("Luxury Villa"))
                .andExpect(jsonPath("$.status").value("AVAILABLE"));
    }

    // 2. Test getting all properties
    @Test
    void testGetAllProperties() throws Exception {

        mockMvc.perform(get("/properties"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON));
    }

    // 3. Test getting a property by ID
    @Test
    void testGetPropertyById() throws Exception {

        String propertyJson = """
            {
                "title": "Apartment",
                "propertyType": "Apartment",
                "listingType": "RENT",
                "address": "Benz Circle",
                "city": "Vijayawada",
                "state": "Andhra Pradesh",
                "pincode": "520010",
                "price": 25000,
                "areaSqft": 1200,
                "bedrooms": 2,
                "bathrooms": 2,
                "description": "Modern apartment",
                "agentId": 2
            }
            """;

        String response = mockMvc.perform(post("/properties")
                .contentType(MediaType.APPLICATION_JSON)
                .content(propertyJson))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long id = Long.valueOf(
                response.replaceAll(".*\"propertyId\":(\\d+).*", "$1"));

        mockMvc.perform(get("/properties/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Apartment"));
    }

    // 4. Test property not found
    @Test
    void testGetPropertyNotFound() throws Exception {

        mockMvc.perform(get("/properties/999999"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Property not found"));
    }

    // 5. Test updating a property
    @Test
    void testUpdateProperty() throws Exception {

        String propertyJson = """
            {
                "title": "Updated Villa",
                "propertyType": "Villa",
                "listingType": "SALE",
                "address": "MG Road",
                "city": "Vijayawada",
                "state": "Andhra Pradesh",
                "pincode": "520001",
                "price": 9500000,
                "areaSqft": 2500,
                "bedrooms": 4,
                "bathrooms": 3,
                "description": "Updated villa",
                "status": "AVAILABLE",
                "agentId": 1
            }
            """;

        String response = mockMvc.perform(post("/properties")
                .contentType(MediaType.APPLICATION_JSON)
                .content(propertyJson))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long id = Long.valueOf(
                response.replaceAll(".*\"propertyId\":(\\d+).*", "$1"));

        String updateJson = """
            {
                "title": "Premium Updated Villa",
                "propertyType": "Villa",
                "listingType": "SALE",
                "address": "Benz Circle",
                "city": "Vijayawada",
                "state": "Andhra Pradesh",
                "pincode": "520010",
                "price": 10000000,
                "areaSqft": 2600,
                "bedrooms": 5,
                "bathrooms": 4,
                "description": "Premium villa",
                "status": "AVAILABLE",
                "agentId": 1
            }
            """;

        mockMvc.perform(put("/properties/" + id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title")
                        .value("Premium Updated Villa"));
    }

    // 6. Test deleting a property
    @Test
    void testDeleteProperty() throws Exception {

        String propertyJson = """
            {
                "title": "Property to Delete",
                "propertyType": "House",
                "listingType": "SALE",
                "address": "Auto Nagar",
                "city": "Vijayawada",
                "state": "Andhra Pradesh",
                "pincode": "520007",
                "price": 5000000,
                "areaSqft": 1500,
                "bedrooms": 3,
                "bathrooms": 2,
                "description": "Test property",
                "agentId": 3
            }
            """;

        String response = mockMvc.perform(post("/properties")
                .contentType(MediaType.APPLICATION_JSON)
                .content(propertyJson))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long id = Long.valueOf(
                response.replaceAll(".*\"propertyId\":(\\d+).*", "$1"));

        mockMvc.perform(delete("/properties/" + id))
                .andExpect(status().isOk())
                .andExpect(content()
                        .string("Property deleted successfully"));

        mockMvc.perform(get("/properties/" + id))
                .andExpect(status().isNotFound());
    }
}