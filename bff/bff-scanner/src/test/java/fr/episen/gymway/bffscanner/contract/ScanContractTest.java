package fr.episen.gymway.bffscanner.contract;

import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class ScanContractTest {

    private final ObjectMapper mapper = JsonMapper.builder()
            .findAndAddModules()
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .build();

    @Test
    void deserializeRequest() throws Exception {
        String json = """
            {"requestId":"r-1","scannerId":"salle1-entree","qrCode":"abc","scannedAt":"2026-12-16T15:50:00Z"}
            """;
        ScanRequest req = mapper.readValue(json, ScanRequest.class);
        assertEquals("r-1", req.requestId());
        assertEquals("salle1-entree", req.scannerId());
        assertEquals(Instant.parse("2026-12-16T15:50:00Z"), req.scannedAt());
    }

    @Test
    void deniedResponseHasReasonAndNoSlotType() throws Exception {
        var req = new ScanRequest("r-1", "salle1-entree", "abc", Instant.now());
        JsonNode node = mapper.readTree(mapper.writeValueAsString(ScanResponse.denied(req, DenyReason.NO_RESERVATION)));
        assertEquals("DENIED", node.get("decision").asText());
        assertEquals("NO_RESERVATION", node.get("reason").asText());
        assertEquals("r-1", node.get("requestId").asText());
        assertFalse(node.has("slotType"));
    }

    @Test
    void grantedResponseHasSlotTypeAndNoReason() throws Exception {
        var req = new ScanRequest("r-2", "salle1-entree", "abc", Instant.now());
        JsonNode node = mapper.readTree(mapper.writeValueAsString(ScanResponse.granted(req, SlotType.COURSE)));
        assertEquals("GRANTED", node.get("decision").asText());
        assertEquals("COURSE", node.get("slotType").asText());
        assertFalse(node.has("reason"));
    }
}