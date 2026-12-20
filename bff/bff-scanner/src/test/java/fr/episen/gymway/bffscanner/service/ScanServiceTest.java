package fr.episen.gymway.bffscanner.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import fr.episen.gymway.bffscanner.client.AccessClient;
import fr.episen.gymway.bffscanner.client.AccessClient.PassageRequest;
import fr.episen.gymway.bffscanner.client.PlanningClient;
import fr.episen.gymway.bffscanner.client.SubscriptionClient;
import fr.episen.gymway.bffscanner.contract.*;
import fr.episen.gymway.bffscanner.error.DenyException;
import fr.episen.gymway.bffscanner.error.ServiceUnavailableException;
import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class ScanServiceTest {

    private final AccessClient access = mock(AccessClient.class);
    private final SubscriptionClient subscriptions = mock(SubscriptionClient.class);
    private final PlanningClient planning = mock(PlanningClient.class);
    private final Instant now = Instant.parse("2026-12-17T10:00:00Z");
    private final ScanService service =
            new ScanService(access, subscriptions, planning, Clock.fixed(now, ZoneOffset.UTC));

    private final UUID gym = UUID.randomUUID();
    private final UUID user = UUID.randomUUID();
    private final UUID scan = UUID.randomUUID();
    private final ScanRequest request =
            new ScanRequest(scan.toString(), "tok", OffsetDateTime.parse("2026-12-17T11:00:00+01:00"));

    @BeforeEach
    void qrIsValid() {
        when(access.verifyQr("tok")).thenReturn(user);
    }

    private PassageRequest recordedPassage() {
        ArgumentCaptor<PassageRequest> captor = ArgumentCaptor.forClass(PassageRequest.class);
        verify(access).recordPassage(captor.capture());
        return captor.getValue();
    }

    @Test
    void grantedWhenEverythingIsValid() {
        ScanResponse r = service.handle(gym, "entree-1", request);
        assertEquals(ScanResult.GRANTED, r.result());
        assertNull(r.reason());
        assertEquals(scan.toString(), r.scanId());
        PassageRequest p = recordedPassage();
        assertEquals(ScanResult.GRANTED, p.result());
        assertEquals(user, p.userId());
        assertEquals(gym, p.gymId());
    }

    @Test
    void expiredQrStopsAtFirstStep() {
        doThrow(new DenyException(DenyReason.QR_EXPIRED)).when(access).verifyQr("tok");
        ScanResponse r = service.handle(gym, "entree-1", request);
        assertEquals(ScanResult.DENIED, r.result());
        assertEquals(DenyReason.QR_EXPIRED, r.reason());
        verifyNoInteractions(subscriptions, planning);
        assertNull(recordedPassage().userId());
    }

    @Test
    void noSubscriptionStopsBeforePlanning() {
        doThrow(new DenyException(DenyReason.NO_ACTIVE_SUBSCRIPTION))
                .when(subscriptions).requireActive(user, gym);
        ScanResponse r = service.handle(gym, "entree-1", request);
        assertEquals(DenyReason.NO_ACTIVE_SUBSCRIPTION, r.reason());
        verifyNoInteractions(planning);
        assertEquals(user, recordedPassage().userId());
    }

    @Test
    void noCurrentBookingIsDenied() {
        doThrow(new DenyException(DenyReason.NO_CURRENT_BOOKING))
                .when(planning).requireCurrentBooking(user, gym, now);
        ScanResponse r = service.handle(gym, "entree-1", request);
        assertEquals(ScanResult.DENIED, r.result());
        assertEquals(DenyReason.NO_CURRENT_BOOKING, r.reason());
    }

    @Test
    void unavailableServiceIsDeniedWithoutReason() {
        doThrow(new ServiceUnavailableException("planning-service", null))
                .when(planning).requireCurrentBooking(user, gym, now);
        ScanResponse r = service.handle(gym, "entree-1", request);
        assertEquals(ScanResult.DENIED, r.result());
        assertNull(r.reason());
    }

    @Test
    void journalFailureDoesNotChangeTheAnswer() {
        doThrow(new ServiceUnavailableException("access-service", null))
                .when(access).recordPassage(any());
        assertEquals(ScanResult.GRANTED, service.handle(gym, "entree-1", request).result());
    }
}