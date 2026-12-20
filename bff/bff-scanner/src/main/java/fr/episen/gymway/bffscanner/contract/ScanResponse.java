package fr.episen.gymway.bffscanner.contract;

public record ScanResponse(String scanId, ScanResult result, DenyReason reason) {

    public static ScanResponse granted(String scanId) {
        return new ScanResponse(scanId, ScanResult.GRANTED, null);
    }

    public static ScanResponse denied(String scanId, DenyReason reason) {
        return new ScanResponse(scanId, ScanResult.DENIED, reason);
    }
}