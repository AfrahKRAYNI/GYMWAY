package fr.episen.gymway.access.repository;

import static org.junit.jupiter.api.Assertions.*;

import fr.episen.gymway.access.domain.*;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

@DataJpaTest
class PassageRepositoryTest {

    @Autowired
    private PassageRepository repository;

    private Passage passage(UUID scanId, UUID userId, Instant at) {
        return new Passage(scanId, userId, UUID.randomUUID(), "entree-1",
                ScanResult.DENIED, DenyReason.NO_CURRENT_BOOKING, at);
    }

    @Test
    void sameScanIdCannotBeSavedTwice() {
        UUID scan = UUID.randomUUID();
        repository.saveAndFlush(passage(scan, UUID.randomUUID(), Instant.now()));
        assertThrows(DataIntegrityViolationException.class,
                () -> repository.saveAndFlush(passage(scan, UUID.randomUUID(), Instant.now())));
    }

    @Test
    void findByScanId() {
        UUID scan = UUID.randomUUID();
        repository.save(passage(scan, UUID.randomUUID(), Instant.now()));
        assertTrue(repository.findByScanId(scan).isPresent());
        assertTrue(repository.findByScanId(UUID.randomUUID()).isEmpty());
    }

    @Test
    void lastPassagesOfUserAreSortedFromNewestToOldest() {
        UUID user = UUID.randomUUID();
        UUID older = UUID.randomUUID();
        UUID newer = UUID.randomUUID();
        repository.save(passage(older, user, Instant.parse("2026-12-17T10:00:00Z")));
        repository.save(passage(newer, user, Instant.parse("2026-12-17T11:00:00Z")));
        repository.save(passage(UUID.randomUUID(), UUID.randomUUID(), Instant.parse("2026-12-17T12:00:00Z")));

        List<Passage> result = repository.findTop20ByUserIdOrderByAtDesc(user);

        assertEquals(2, result.size());
        assertEquals(newer, result.get(0).getScanId());
    }
}