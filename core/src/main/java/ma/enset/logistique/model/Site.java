package ma.enset.logistique.model;

import java.util.Objects;

/**
 * Site du reseau : depot, centre de tri ou point relais.
 * Deux sites sont egaux lorsqu'ils portent le meme code.
 */
public final class Site {

    private final String code;
    private final String nom;
    private final TypeSite type;

    public Site(String code, String nom, TypeSite type) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Le code du site est obligatoire");
        }
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom du site est obligatoire");
        }
        if (type == null) {
            throw new IllegalArgumentException("Le type du site est obligatoire");
        }
        this.code = code;
        this.nom = nom;
        this.type = type;
    }

    public String getCode() {
        return code;
    }

    public String getNom() {
        return nom;
    }

    public TypeSite getType() {
        return type;
    }

    @Override
    public boolean equals(Object autre) {
        if (this == autre) {
            return true;
        }
        if (!(autre instanceof Site site)) {
            return false;
        }
        return code.equals(site.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code);
    }

    @Override
    public String toString() {
        return code + " - " + nom;
    }
}
