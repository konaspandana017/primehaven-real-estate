
package soa.repo;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import soa.model.Inquiry;

@DataJpaTest
class InquiryRepoTest {

    @Autowired
    private InquiryRepo inquiryRepo;

    private Inquiry createInquiry() {

        Inquiry inquiry = new Inquiry();

        inquiry.setUserId(1L);
        inquiry.setPropertyId(2L);
        inquiry.setMessage("Interested in this property");
        inquiry.setStatus("OPEN");

        return inquiry;
    }

    // 1. Save inquiry
    @Test
    void testSaveInquiry() {

        Inquiry saved = inquiryRepo.save(createInquiry());

        assertNotNull(saved.getInquiryId());
        assertEquals(2L, saved.getPropertyId());
    }

    // 2. Find all inquiries
    @Test
    void testFindAllInquiries() {

        inquiryRepo.save(createInquiry());

        List<Inquiry> result = inquiryRepo.findAll();

        assertEquals(1, result.size());
    }

    // 3. Find inquiry by ID
    @Test
    void testFindInquiryById() {

        Inquiry saved = inquiryRepo.save(createInquiry());

        Optional<Inquiry> result =
                inquiryRepo.findById(saved.getInquiryId());

        assertTrue(result.isPresent());
        assertEquals("OPEN", result.get().getStatus());
    }

    // 4. Find inquiry by invalid ID
    @Test
    void testFindInquiryNotFound() {

        Optional<Inquiry> result =
                inquiryRepo.findById(99L);

        assertTrue(result.isEmpty());
    }

    // 5. Delete inquiry
    @Test
    void testDeleteInquiry() {

        Inquiry saved = inquiryRepo.save(createInquiry());

        inquiryRepo.deleteById(saved.getInquiryId());

        assertFalse(
                inquiryRepo.findById(saved.getInquiryId()).isPresent());
    }

    // 6. Count inquiries
    @Test
    void testCountInquiries() {

        inquiryRepo.save(createInquiry());

        assertEquals(1, inquiryRepo.count());
    }
}
