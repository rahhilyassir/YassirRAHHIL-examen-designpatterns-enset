package ma.enset.logistique.exception;

/**
 * Signale une operation interdite dans l'etat courant de l'expedition.
 */
public class TransitionInterditeException extends RuntimeException {

    public TransitionInterditeException(String message) {
        super(message);
    }
}
