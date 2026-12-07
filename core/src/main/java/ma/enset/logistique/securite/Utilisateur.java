package ma.enset.logistique.securite;

/**
 * Utilisateur connecte et son role.
 */
public record Utilisateur(String identifiant, Role role) {

    public Utilisateur {
        if (identifiant == null || identifiant.isBlank()) {
            throw new IllegalArgumentException("L'identifiant de l'utilisateur est obligatoire");
        }
        if (role == null) {
            throw new IllegalArgumentException("Le role de l'utilisateur est obligatoire");
        }
    }
}
