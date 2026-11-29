
package soa.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import jakarta.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestClient;

import soa.model.Inquiry;
import soa.repo.InquiryRepo;

@ExtendWith(MockitoExtension.class)
class InquiryServiceTest {

    @Mock
    private InquiryRepo inquiryRepo;

    @Mock
    private RestClient restClient;

    @Mock
    private HttpServletRequest request;

    @InjectMocks
    private InquiryService inquiryService;

    private Inquiry inquiry;

    @BeforeEach
    void setUp() {
        inquiry = new Inquiry();
        inquiry.setUserId(1L);
        inquiry.setPropertyId(2L);
        inquiry.setMessage("Interested in this property");
        inquiry.setStatus("OPEN");
    }

    // 1. Get all inquiries
    @Test
    void testGetAllInquiries() {

        when(inquiryRepo.findAll())
                .thenReturn(List.of(inquiry));

        List<Inquiry> result =
                inquiryService.getAllInquiries();

        assertEquals(1, result.size());
    }

    // 2. Get inquiry by ID
    @Test
    void testGetInquiryById() {

        when(inquiryRepo.findById(1L))
                .thenReturn(Optional.of(inquiry));

        Inquiry result =
                inquiryService.getInquiryById(1L);

        assertNotNull(result);
        assertEquals(2L, result.getPropertyId());
    }

    // 3. Inquiry not found
    @Test
    void testGetInquiryByIdNotFound() {

        when(inquiryRepo.findById(99L))
                .thenReturn(Optional.empty());

        Inquiry result =
                inquiryService.getInquiryById(99L);

        assertNull(result);
    }

    // 4. Update inquiry
    @Test
    void testUpdateInquiry() {

        Inquiry updated = new Inquiry();
        updated.setUserId(2L);
        updated.setPropertyId(3L);
        updated.setMessage("Updated inquiry");
        updated.setStatus("CLOSED");

        when(inquiryRepo.findById(1L))
                .thenReturn(Optional.of(inquiry));

        when(inquiryRepo.save(inquiry))
                .thenReturn(inquiry);

        Inquiry result =
                inquiryService.updateInquiry(1L, updated);

        assertNotNull(result);
        assertEquals("Updated inquiry", result.getMessage());
        assertEquals("CLOSED", result.getStatus());
    }

    // 5. Update inquiry not found
    @Test
    void testUpdateInquiryNotFound() {

        when(inquiryRepo.findById(99L))
                .thenReturn(Optional.empty());

        Inquiry result =
                inquiryService.updateInquiry(99L, inquiry);

        assertNull(result);
        verify(inquiryRepo, never()).save(any(Inquiry.class));
    }

    // 6. Delete inquiry
    @Test
    void testDeleteInquiry() {

        inquiryService.deleteInquiry(1L);

        verify(inquiryRepo).deleteById(1L);
    }

    // 7. Add inquiry - property service call
    // The RestClient call will be tested separately
    @Test
    void testAddInquiryRequiresPropertyService() {

        when(request.getHeader("Authorization"))
                .thenReturn("Bearer test-token");

        // No RestClient response is configured.
        // An incomplete mock call returns null and is caught
        // by the service's exception handler.

        Inquiry result = inquiryService.addInquiry(inquiry);

        assertNull(result);
        verify(inquiryRepo, never()).save(any(Inquiry.class));
    }
}
