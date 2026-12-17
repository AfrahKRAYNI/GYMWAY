package fr.episen.gymway.bffscanner.error;

/** Un service ne répond pas (panne, timeout, erreur ). */
public class ServiceUnavailableException extends RuntimeException {

    public ServiceUnavailableException(String service, Throwable cause) {
        super(service + " indisponible", cause);
    }
}