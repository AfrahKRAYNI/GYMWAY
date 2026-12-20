package fr.episen.gymway.access.web;

import fr.episen.gymway.access.domain.*;
import fr.episen.gymway.access.repository.PassageRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/passages")
public class PassageController {

    public record PassageRequest(
            @NotNull UUID scanId,
            UUID userId,
            @NotNull UUID gymId,
            @NotBlank String scannerId,
            @NotNull ScanResult result,
            DenyReason reason,
            @NotNull OffsetDateTime at) {}

    public record PassageView(UUID id, UUID scanId, UUID userId, UUID gymId, String scannerId,
                              ScanResult result, DenyReason reason, Instant at) {
        static PassageView from(Passage p) {
            return new PassageView(p.getId(), p.getScanId(), p.getUserId(), p.getGymId(),
                    p.getScannerId(), p.getResult(), p.getReason(), p.getAt());
        }
    }

    private final PassageRepository repository;

    public PassageController(PassageRepository repository) {
        this.repository = repository;
    }

    // Appelé par bff-scanner après chaque décision. Idempotent : un scan reçu deux fois renvoie 200.
    @PostMapping
    public ResponseEntity<PassageView> create(@Valid @RequestBody PassageRequest r) {
        Optional<Passage> existing = repository.findByScanId(r.scanId());
        if (existing.isPresent()) {
            return ResponseEntity.ok(PassageView.from(existing.get()));
        }
        Passage saved = repository.save(new Passage(r.scanId(), r.userId(), r.gymId(), r.scannerId(),
                r.result(), r.reason(), r.at().toInstant()));
        return ResponseEntity.status(HttpStatus.CREATED).body(PassageView.from(saved));
    }

    // Pour la démo : consulter le journal des entrées
    @GetMapping
    public List<PassageView> list(@RequestParam(required = false) UUID userId) {
        List<Passage> passages = (userId == null)
                ? repository.findTop20ByOrderByAtDesc()
                : repository.findTop20ByUserIdOrderByAtDesc(userId);
        return passages.stream().map(PassageView::from).toList();
    }
}