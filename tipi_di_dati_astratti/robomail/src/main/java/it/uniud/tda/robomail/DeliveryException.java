package it.uniud.tda.robomail;

/** Segnala che il servizio di consegna non ha accettato una richiesta. */
public final class DeliveryException extends RuntimeException {
    public DeliveryException(String message) {
        super(message);
    }
}
