
package soa.repo;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import soa.model.Visit;

@DataJpaTest
class VisitRepoTest {

    @Autowired
    private VisitRepo visitRepo;

    private Visit createVisit() {

        Visit visit = new Visit();

        visit.setPropertyId(2L);
        visit.setUserId(1L);
        visit.setVisitDate(LocalDate.now().plusDays(1));
        visit.setStatus("SCHEDULED");

        return visit;
    }

    // 1. Save visit
    @Test
    void testSaveVisit() {

        Visit saved = visitRepo.save(createVisit());

        assertNotNull(saved.getVisitId());
        assertEquals(2L, saved.getPropertyId());
    }

    // 2. Find all visits
    @Test
    void testFindAllVisits() {

        visitRepo.save(createVisit());

        List<Visit> result = visitRepo.findAll();

        assertEquals(1, result.size());
    }

    // 3. Find visit by ID
    @Test
    void testFindVisitById() {

        Visit saved = visitRepo.save(createVisit());

        Optional<Visit> result =
                visitRepo.findById(saved.getVisitId());

        assertTrue(result.isPresent());
        assertEquals("SCHEDULED", result.get().getStatus());
    }

    // 4. Find visit by invalid ID
    @Test
    void testFindVisitNotFound() {

        Optional<Visit> result =
                visitRepo.findById(99L);

        assertTrue(result.isEmpty());
    }

    // 5. Check duplicate scheduled visit
    @Test
    void testExistsByPropertyUserDateAndStatus() {

        Visit saved = visitRepo.save(createVisit());

        boolean result =
                visitRepo.existsByPropertyIdAndUserIdAndVisitDateAndStatus(
                        saved.getPropertyId(),
                        saved.getUserId(),
                        saved.getVisitDate(),
                        "SCHEDULED");

        assertTrue(result);
    }

    // 6. Check scheduled visit does not exist
    @Test
    void testScheduledVisitDoesNotExist() {

        boolean result =
                visitRepo.existsByPropertyIdAndUserIdAndVisitDateAndStatus(
                        99L,
                        99L,
                        LocalDate.now().plusDays(5),
                        "SCHEDULED");

        assertFalse(result);
    }

    // 7. Delete visit
    @Test
    void testDeleteVisit() {

        Visit saved = visitRepo.save(createVisit());

        visitRepo.deleteById(saved.getVisitId());

        assertFalse(
                visitRepo.findById(saved.getVisitId()).isPresent());
    }

    // 8. Count visits
    @Test
    void testCountVisits() {

        visitRepo.save(createVisit());

        assertEquals(1, visitRepo.count());
    }
}
