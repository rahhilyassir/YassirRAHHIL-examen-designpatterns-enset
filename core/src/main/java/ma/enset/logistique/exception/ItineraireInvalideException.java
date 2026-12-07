package ma.enset.logistique.exception;

/**
 * Signale qu'un itineraire ne respecte pas les regles de continuite ou qu'il est vide.
 */
public class ItineraireInvalideException extends RuntimeException {

    public ItineraireInvalideException(String message) {
        super(message);
    }
}
