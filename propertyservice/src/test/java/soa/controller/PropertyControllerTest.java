
package soa.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import soa.model.Property;
import soa.service.PropertyService;

@ExtendWith(MockitoExtension.class)
class PropertyControllerTest {

    @Mock
    private PropertyService propertyService;

    @InjectMocks
    private PropertyController propertyController;

    private MockMvc mockMvc;

    private Property property;

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders
                .standaloneSetup(propertyController)
                .build();

        property = new Property();
        property.setPropertyId(1L);
        property.setTitle("2BHK Apartment");
        property.setPropertyType("Apartment");
        property.setListingType("SALE");
        property.setAddress("Benz Circle");
        property.setCity("Vijayawada");
        property.setState("Andhra Pradesh");
        property.setPincode("520010");
        property.setPrice(5500000);
        property.setAreaSqft(1200);
        property.setBedrooms(2);
        property.setBathrooms(2);
        property.setDescription("Spacious apartment");
        property.setStatus("AVAILABLE");
        property.setAgentId(1L);
    }

    // 1. Add property
    @Test
    void testAddProperty() throws Exception {

        when(propertyService.addProperty(any(Property.class)))
                .thenReturn(property);

        mockMvc.perform(post("/properties")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "title": "2BHK Apartment",
                            "propertyType": "Apartment",
                            "listingType": "SALE",
                            "address": "Benz Circle",
                            "city": "Vijayawada",
                            "state": "Andhra Pradesh",
                            "pincode": "520010",
                            "price": 5500000,
                            "areaSqft": 1200,
                            "bedrooms": 2,
                            "bathrooms": 2,
                            "description": "Spacious apartment",
                            "status": "AVAILABLE",
                            "agentId": 1
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title")
                        .value("2BHK Apartment"));

        verify(propertyService).addProperty(any(Property.class));
    }

    // 2. Get all properties
    @Test
    void testGetAllProperties() throws Exception {

        when(propertyService.getAllProperties())
                .thenReturn(java.util.List.of(property));

        mockMvc.perform(get("/properties"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title")
                        .value("2BHK Apartment"));
    }

    // 3. Get property by ID
    @Test
    void testGetPropertyById() throws Exception {

        when(propertyService.getPropertyById(1L))
                .thenReturn(property);

        mockMvc.perform(get("/properties/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.propertyId").value(1))
                .andExpect(jsonPath("$.title")
                        .value("2BHK Apartment"));
    }

    // 4. Property not found
    @Test
    void testGetPropertyByIdNotFound() throws Exception {

        when(propertyService.getPropertyById(99L))
                .thenReturn(null);

        mockMvc.perform(get("/properties/99"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Property not found"));
    }

    // 5. Update property
    @Test
    void testUpdateProperty() throws Exception {

        when(propertyService.updateProperty(
                eq(1L), any(Property.class)))
                .thenReturn(property);

        mockMvc.perform(put("/properties/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "title": "Updated Apartment",
                            "price": 7500000
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title")
                        .value("2BHK Apartment"));
    }

    // 6. Update property not found
    @Test
    void testUpdatePropertyNotFound() throws Exception {

        when(propertyService.updateProperty(
                eq(99L), any(Property.class)))
                .thenReturn(null);

        mockMvc.perform(put("/properties/99")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "title": "Updated Apartment"
                        }
                        """))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Property not found"));
    }

    // 7. Delete property
    @Test
    void testDeleteProperty() throws Exception {

        when(propertyService.getPropertyById(1L))
                .thenReturn(property);

        mockMvc.perform(delete("/properties/1"))
                .andExpect(status().isOk())
                .andExpect(content()
                        .string("Property deleted successfully"));

        verify(propertyService).deleteProperty(1L);
    }

    // 8. Delete property not found
    @Test
    void testDeletePropertyNotFound() throws Exception {

        when(propertyService.getPropertyById(99L))
                .thenReturn(null);

        mockMvc.perform(delete("/properties/99"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Property not found"));

        verify(propertyService, never()).deleteProperty(99L);
    }
}
