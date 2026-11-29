
package soa.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import soa.model.Property;
import soa.repo.PropertyRepo;

@ExtendWith(MockitoExtension.class)
class PropertyServiceTest {

    @Mock
    private PropertyRepo propertyRepo;

    @InjectMocks
    private PropertyService propertyService;

    private Property property;

    @BeforeEach
    void setUp() {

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

    // TEST 1: Add property
    @Test
    void testAddProperty() {

        when(propertyRepo.save(property))
                .thenReturn(property);

        Property result =
                propertyService.addProperty(property);

        assertNotNull(result);
        assertEquals("2BHK Apartment", result.getTitle());
        assertNotNull(result.getCreatedAt());

        verify(propertyRepo, times(1)).save(property);
    }

    // TEST 2: Default property status
    @Test
    void testDefaultPropertyStatus() {

        property.setStatus(null);

        when(propertyRepo.save(property))
                .thenReturn(property);

        Property result =
                propertyService.addProperty(property);

        assertEquals("AVAILABLE", result.getStatus());
    }

    // TEST 3: Get all properties
    @Test
    void testGetAllProperties() {

        List<Property> properties =
                Arrays.asList(property);

        when(propertyRepo.findAll())
                .thenReturn(properties);

        List<Property> result =
                propertyService.getAllProperties();

        assertEquals(1, result.size());
        assertEquals("2BHK Apartment",
                result.get(0).getTitle());
    }

    // TEST 4: Get property by ID
    @Test
    void testGetPropertyById() {

        when(propertyRepo.findById(1L))
                .thenReturn(Optional.of(property));

        Property result =
                propertyService.getPropertyById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getPropertyId());
    }

    // TEST 5: Property not found
    @Test
    void testGetPropertyByIdNotFound() {

        when(propertyRepo.findById(99L))
                .thenReturn(Optional.empty());

        Property result =
                propertyService.getPropertyById(99L);

        assertNull(result);
    }

    // TEST 6: Update property
    @Test
    void testUpdateProperty() {

        Property updatedProperty = new Property();

        updatedProperty.setTitle("Luxury 3BHK Apartment");
        updatedProperty.setPropertyType("Apartment");
        updatedProperty.setListingType("SALE");
        updatedProperty.setAddress("Benz Circle");
        updatedProperty.setCity("Vijayawada");
        updatedProperty.setState("Andhra Pradesh");
        updatedProperty.setPincode("520010");
        updatedProperty.setPrice(7500000);
        updatedProperty.setAreaSqft(1600);
        updatedProperty.setBedrooms(3);
        updatedProperty.setBathrooms(3);
        updatedProperty.setDescription("Luxury apartment");
        updatedProperty.setStatus("AVAILABLE");
        updatedProperty.setAgentId(1L);

        when(propertyRepo.findById(1L))
                .thenReturn(Optional.of(property));

        when(propertyRepo.save(property))
                .thenReturn(property);

        Property result =
                propertyService.updateProperty(1L, updatedProperty);

        assertNotNull(result);
        assertEquals("Luxury 3BHK Apartment",
                result.getTitle());
        assertEquals(7500000, result.getPrice());

        verify(propertyRepo).save(property);
    }

    // TEST 7: Update nonexistent property
    @Test
    void testUpdatePropertyNotFound() {

        when(propertyRepo.findById(99L))
                .thenReturn(Optional.empty());

        Property result =
                propertyService.updateProperty(99L, property);

        assertNull(result);

        verify(propertyRepo, never()).save(any(Property.class));
    }

    // TEST 8: Delete property
    @Test
    void testDeleteProperty() {

        propertyService.deleteProperty(1L);

        verify(propertyRepo, times(1))
                .deleteById(1L);
    }
}
