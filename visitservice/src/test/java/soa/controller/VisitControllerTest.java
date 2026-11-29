
package soa.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.LocalDate;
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

import soa.model.Visit;
import soa.service.VisitService;

@ExtendWith(MockitoExtension.class)
class VisitControllerTest {

    @Mock
    private VisitService visitService;

    @InjectMocks
    private VisitController visitController;

    private MockMvc mockMvc;

    private Visit visit;

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders
                .standaloneSetup(visitController)
                .build();

        visit = new Visit();
        visit.setPropertyId(2L);
        visit.setUserId(1L);
        visit.setVisitDate(LocalDate.now().plusDays(1));
        visit.setStatus("SCHEDULED");
    }

    // 1. Add visit successfully
    @Test
    void testAddVisit() throws Exception {

        when(visitService.addVisit(any(Visit.class)))
                .thenReturn(visit);

        mockMvc.perform(post("/visits")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "propertyId": 2,
                            "userId": 1,
                            "visitDate": "%s",
                            "status": "SCHEDULED"
                        }
                        """.formatted(LocalDate.now().plusDays(1))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.propertyId").value(2))
                .andExpect(jsonPath("$.userId").value(1));

        verify(visitService).addVisit(any(Visit.class));
    }

    // 2. Property unavailable
    @Test
    void testAddVisitPropertyUnavailable() throws Exception {

        when(visitService.addVisit(any(Visit.class)))
                .thenReturn(null);

        mockMvc.perform(post("/visits")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "propertyId": 99,
                            "userId": 1,
                            "visitDate": "%s"
                        }
                        """.formatted(LocalDate.now().plusDays(1))))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(
                        "Property does not exist or is not available for visit"));
    }

    // 3. Get all visits
    @Test
    void testGetAllVisits() throws Exception {

        when(visitService.getAllVisits())
                .thenReturn(List.of(visit));

        mockMvc.perform(get("/visits"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].propertyId").value(2));
    }

    // 4. Get visit by ID
    @Test
    void testGetVisitById() throws Exception {

        when(visitService.getVisitById(1L))
                .thenReturn(visit);

        mockMvc.perform(get("/visits/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.propertyId").value(2))
                .andExpect(jsonPath("$.userId").value(1));
    }

    // 5. Update visit
    @Test
    void testUpdateVisit() throws Exception {

        when(visitService.updateVisit(
                eq(1L), any(Visit.class)))
                .thenReturn(visit);

        mockMvc.perform(put("/visits/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "propertyId": 2,
                            "userId": 1,
                            "visitDate": "%s",
                            "status": "SCHEDULED"
                        }
                        """.formatted(LocalDate.now().plusDays(2))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.propertyId").value(2));
    }

    // 6. Cancel visit successfully
    @Test
    void testCancelVisit() throws Exception {

        Visit cancelledVisit = new Visit();
        cancelledVisit.setPropertyId(2L);
        cancelledVisit.setUserId(1L);
        cancelledVisit.setVisitDate(LocalDate.now().plusDays(1));
        cancelledVisit.setStatus("CANCELLED");

        when(visitService.cancelVisit(1L))
                .thenReturn(cancelledVisit);

        mockMvc.perform(put("/visits/1/cancel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    // 7. Cancel nonexistent or already-cancelled visit
    @Test
    void testCancelVisitFailure() throws Exception {

        when(visitService.cancelVisit(99L))
                .thenReturn(null);

        mockMvc.perform(put("/visits/99/cancel"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(
                        "Visit does not exist or is already cancelled"));
    }

    // 8. Delete visit
    @Test
    void testDeleteVisit() throws Exception {

        mockMvc.perform(delete("/visits/1"))
                .andExpect(status().isOk())
                .andExpect(content().string(
                        "Visit deleted successfully"));

        verify(visitService).deleteVisit(1L);
    }

    // 9. Duplicate visit request
    @Test
    void testDuplicateVisit() throws Exception {

        when(visitService.addVisit(any(Visit.class)))
                .thenThrow(new IllegalArgumentException(
                        "A visit is already scheduled for this property, user and date"));

        mockMvc.perform(post("/visits")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "propertyId": 2,
                            "userId": 1,
                            "visitDate": "%s"
                        }
                        """.formatted(LocalDate.now().plusDays(1))))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(
                        "A visit is already scheduled for this property, user and date"));
    }
}
