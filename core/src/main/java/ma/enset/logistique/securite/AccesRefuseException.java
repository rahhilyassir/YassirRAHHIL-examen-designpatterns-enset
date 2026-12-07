package ma.enset.logistique.securite;

/**
 * Signale qu'une operation sensible a ete refusee faute d'autorisation.
 */
public class AccesRefuseException extends RuntimeException {

    public AccesRefuseException(String message) {
        super(message);
    }
}
