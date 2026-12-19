package fr.episen.gymway.bffscanner.contract;

import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class ScanContractTest {

    private final ObjectMapper mapper = JsonMapper.builder().findAndAddModules().build();

    @Test
    void deserializeRequest() throws Exception {
        String json = """
            {"scanId":"s-1","token":"abc","scannedAt":"2026-12-17T10:00:00+01:00"}
            """;
        ScanRequest req = mapper.readValue(json, ScanRequest.class);
        assertEquals("s-1", req.scanId());
        assertEquals("abc", req.token());
        assertEquals(Instant.parse("2026-12-17T09:00:00Z"), req.scannedAt().toInstant());
    }

    @Test
    void deniedResponseCarriesReason() throws Exception {
        JsonNode node = mapper.readTree(
                mapper.writeValueAsString(ScanResponse.denied("s-1", DenyReason.NO_CURRENT_BOOKING)));
        assertEquals("s-1", node.get("scanId").asText());
        assertEquals("DENIED", node.get("result").asText());
        assertEquals("NO_CURRENT_BOOKING", node.get("reason").asText());
    }

    @Test
    void grantedResponseHasNullReason() throws Exception {
        JsonNode node = mapper.readTree(mapper.writeValueAsString(ScanResponse.granted("s-2")));
        assertEquals("GRANTED", node.get("result").asText());
        assertTrue(node.has("reason"));
        assertTrue(node.get("reason").isNull());
    }
}