package ma.enset.logistique.securite;

import java.util.Optional;

/**
 * Contexte de securite porte par le thread courant.
 */
public final class ContexteSecurite {

    private static final ThreadLocal<Utilisateur> UTILISATEUR_COURANT = new ThreadLocal<>();

    private ContexteSecurite() {
    }

    public static void connecter(Utilisateur utilisateur) {
        if (utilisateur == null) {
            throw new IllegalArgumentException("L'utilisateur est obligatoire");
        }
        UTILISATEUR_COURANT.set(utilisateur);
    }

    public static void deconnecter() {
        UTILISATEUR_COURANT.remove();
    }

    public static void clear() {
        deconnecter();
    }

    public static Optional<Utilisateur> utilisateurCourant() {
        return Optional.ofNullable(UTILISATEUR_COURANT.get());
    }
}
