
package soa.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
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

import soa.model.Visit;
import soa.repo.VisitRepo;

@ExtendWith(MockitoExtension.class)

class VisitServiceTest {

    @Mock
    private VisitRepo visitRepo;

    @Mock
    private RestClient restClient;

    @Mock
    private HttpServletRequest request;

    @SuppressWarnings("rawtypes")
    @Mock
    private RestClient.RequestHeadersUriSpec uriSpec;

    @SuppressWarnings("rawtypes")
    @Mock
    private RestClient.RequestHeadersSpec headersSpec;

    @Mock
    private RestClient.ResponseSpec responseSpec;

    @InjectMocks
    private VisitService visitService;

    private Visit visit;

    @BeforeEach
    void setUp() {

        visit = new Visit();
        visit.setPropertyId(2L);
        visit.setUserId(1L);
        visit.setVisitDate(LocalDate.now().plusDays(1));
        visit.setStatus("SCHEDULED");

    }

    // Mock successful Property Service response
    private void mockAvailableProperty() {

        VisitService.PropertyResponse property =
                new VisitService.PropertyResponse(
                        2L,
                        "2BHK Apartment",
                        "Apartment",
                        "AVAILABLE");

        when(request.getHeader("Authorization"))
                .thenReturn("Bearer test-token");

        doReturn(uriSpec).when(restClient).get();

        doReturn(headersSpec)
                .when(uriSpec).uri(anyString());

        doReturn(headersSpec)
                .when(headersSpec)
                .header(eq("Authorization"), any(String[].class));

        when(headersSpec.retrieve())
                .thenReturn(responseSpec);

        when(responseSpec.body(
                VisitService.PropertyResponse.class))
                .thenReturn(property);

    }

    // 1. Successful visit creation
    @Test
    void testAddVisit() {

        when(visitRepo
                .existsByPropertyIdAndUserIdAndVisitDateAndStatus(
                        2L, 1L, visit.getVisitDate(), "SCHEDULED"))
                .thenReturn(false);

        mockAvailableProperty();

        when(visitRepo.save(visit)).thenReturn(visit);

        Visit result = visitService.addVisit(visit);

        assertNotNull(result);
        assertEquals("SCHEDULED", result.getStatus());

        verify(visitRepo).save(visit);

    }

    // 2. Duplicate visit prevention
    @Test
    void testDuplicateVisit() {

        when(visitRepo
                .existsByPropertyIdAndUserIdAndVisitDateAndStatus(
                        2L, 1L, visit.getVisitDate(), "SCHEDULED"))
                .thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> visitService.addVisit(visit));

        verify(visitRepo, never()).save(any(Visit.class));

    }

    // 3. Get all visits
    @Test
    void testGetAllVisits() {

        when(visitRepo.findAll())
                .thenReturn(List.of(visit));

        List<Visit> result = visitService.getAllVisits();

        assertEquals(1, result.size());

    }

    // 4. Get visit by ID
    @Test
    void testGetVisitById() {

        when(visitRepo.findById(1L))
                .thenReturn(Optional.of(visit));

        Visit result = visitService.getVisitById(1L);

        assertNotNull(result);
        assertEquals(2L, result.getPropertyId());

    }

    // 5. Visit not found
    @Test
    void testGetVisitByIdNotFound() {

        when(visitRepo.findById(99L))
                .thenReturn(Optional.empty());

        Visit result = visitService.getVisitById(99L);

        assertNull(result);

    }

    // 6. Update visit
    @Test
    void testUpdateVisit() {

        Visit updated = new Visit();
        updated.setPropertyId(3L);
        updated.setUserId(2L);
        updated.setVisitDate(LocalDate.now().plusDays(3));
        updated.setStatus("SCHEDULED");

        when(visitRepo.findById(1L))
                .thenReturn(Optional.of(visit));

        when(visitRepo.save(visit))
                .thenReturn(visit);

        Visit result = visitService.updateVisit(1L, updated);

        assertNotNull(result);
        assertEquals(3L, result.getPropertyId());
        assertEquals(2L, result.getUserId());

    }

    // 7. Cancel visit
    @Test
    void testCancelVisit() {

        when(visitRepo.findById(1L))
                .thenReturn(Optional.of(visit));

        when(visitRepo.save(visit))
                .thenReturn(visit);

        Visit result = visitService.cancelVisit(1L);

        assertNotNull(result);
        assertEquals("CANCELLED", result.getStatus());

    }

    // 8. Delete visit
    @Test
    void testDeleteVisit() {

        visitService.deleteVisit(1L);

        verify(visitRepo).deleteById(1L);

    }

}
