
package soa.repo;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import soa.model.Property;

@DataJpaTest
class PropertyRepoTest {

    @Autowired
    private PropertyRepo propertyRepo;

    private Property createProperty() {

        Property property = new Property();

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

        return property;
    }

    // 1. Save property
    @Test
    void testSaveProperty() {

        Property saved = propertyRepo.save(createProperty());

        assertNotNull(saved.getPropertyId());
        assertEquals("2BHK Apartment", saved.getTitle());
    }

    // 2. Find all properties
    @Test
    void testFindAllProperties() {

        propertyRepo.save(createProperty());

        List<Property> result = propertyRepo.findAll();

        assertEquals(1, result.size());
    }

    // 3. Find property by ID
    @Test
    void testFindPropertyById() {

        Property saved = propertyRepo.save(createProperty());

        Optional<Property> result =
                propertyRepo.findById(saved.getPropertyId());

        assertTrue(result.isPresent());
        assertEquals("2BHK Apartment", result.get().getTitle());
    }

    // 4. Delete property
    @Test
    void testDeleteProperty() {

        Property saved = propertyRepo.save(createProperty());

        propertyRepo.deleteById(saved.getPropertyId());

        assertFalse(
                propertyRepo.findById(saved.getPropertyId()).isPresent());
    }

    // 5. Count properties
    @Test
    void testCountProperties() {

        propertyRepo.save(createProperty());

        assertEquals(1, propertyRepo.count());
    }
}
