package fr.episen.gymway.bffscanner.contract;

import java.time.OffsetDateTime;

public record ScanRequest(String scanId, String token, OffsetDateTime scannedAt) {}