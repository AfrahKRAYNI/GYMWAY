package fr.episen.gymway.bffscanner.contract;

import java.time.Instant;

public record ScanRequest(String requestId, String scannerId, String qrCode, Instant scannedAt) {}