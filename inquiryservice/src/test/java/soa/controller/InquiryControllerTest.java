
package soa.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import soa.model.Inquiry;
import soa.service.InquiryService;

@ExtendWith(MockitoExtension.class)
class InquiryControllerTest {

    @Mock
    private InquiryService inquiryService;

    @InjectMocks
    private InquiryController inquiryController;

    private MockMvc mockMvc;

    private Inquiry inquiry;

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders
                .standaloneSetup(inquiryController)
                .build();

        inquiry = new Inquiry();
        inquiry.setUserId(1L);
        inquiry.setPropertyId(2L);
        inquiry.setMessage("Interested in this property");
        inquiry.setStatus("OPEN");
    }

    // 1. Add inquiry successfully
    @Test
    void testAddInquiry() throws Exception {

        when(inquiryService.addInquiry(any(Inquiry.class)))
                .thenReturn(inquiry);

        mockMvc.perform(post("/inquiries")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "userId": 1,
                            "propertyId": 2,
                            "message": "Interested in this property",
                            "status": "OPEN"
                        }
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.propertyId").value(2));

        verify(inquiryService).addInquiry(any(Inquiry.class));
    }

    // 2. Property unavailable
    @Test
    void testAddInquiryPropertyUnavailable() throws Exception {

        when(inquiryService.addInquiry(any(Inquiry.class)))
                .thenReturn(null);

        mockMvc.perform(post("/inquiries")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "userId": 1,
                            "propertyId": 99,
                            "message": "Interested in this property"
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(
                        "Property does not exist or is not available for inquiry"));
    }

    // 3. Get all inquiries
    @Test
    void testGetAllInquiries() throws Exception {

        when(inquiryService.getAllInquiries())
                .thenReturn(List.of(inquiry));

        mockMvc.perform(get("/inquiries"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].propertyId").value(2));
    }

    // 4. Get inquiry by ID
    @Test
    void testGetInquiryById() throws Exception {

        when(inquiryService.getInquiryById(1L))
                .thenReturn(inquiry);

        mockMvc.perform(get("/inquiries/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.propertyId").value(2));
    }

    // 5. Inquiry not found
    @Test
    void testGetInquiryByIdNotFound() throws Exception {

        when(inquiryService.getInquiryById(99L))
                .thenReturn(null);

        mockMvc.perform(get("/inquiries/99"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Inquiry not found"));
    }

    // 6. Update inquiry
    @Test
    void testUpdateInquiry() throws Exception {

        when(inquiryService.updateInquiry(
                eq(1L), any(Inquiry.class)))
                .thenReturn(inquiry);

        mockMvc.perform(put("/inquiries/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "userId": 1,
                            "propertyId": 2,
                            "message": "Updated inquiry",
                            "status": "CLOSED"
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.propertyId").value(2));
    }

    // 7. Update inquiry not found
    @Test
    void testUpdateInquiryNotFound() throws Exception {

        when(inquiryService.updateInquiry(
                eq(99L), any(Inquiry.class)))
                .thenReturn(null);

        mockMvc.perform(put("/inquiries/99")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "userId": 1,
                            "propertyId": 2,
                            "message": "Updated inquiry"
                        }
                        """))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Inquiry not found"));
    }

    // 8. Delete inquiry
    @Test
    void testDeleteInquiry() throws Exception {

        when(inquiryService.getInquiryById(1L))
                .thenReturn(inquiry);

        mockMvc.perform(delete("/inquiries/1"))
                .andExpect(status().isOk())
                .andExpect(content().string(
                        "Inquiry deleted successfully"));

        verify(inquiryService).deleteInquiry(1L);
    }
}
