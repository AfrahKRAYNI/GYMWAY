package fr.episen.gymway.bffscanner.error;

import fr.episen.gymway.bffscanner.contract.DenyReason;

/** Refus métier : l'accès est refusé pour une raison connue du contrat. */
public class DenyException extends RuntimeException {

    private final DenyReason reason;

    public DenyException(DenyReason reason) {
        super(reason.name());
        this.reason = reason;
    }

    public DenyReason getReason() { return reason; }
}