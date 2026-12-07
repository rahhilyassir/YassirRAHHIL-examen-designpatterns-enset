package ma.enset.logistique.aspect;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Journal en memoire des appels du modele, alimente par l'aspect de journalisation.
 */
public final class JournalAppels {

    public enum Resultat {
        SUCCES,
        EXCEPTION
    }

    public record Entree(String methode, Resultat resultat, String typeException, String messageException) {

        public Entree {
            Objects.requireNonNull(methode, "La methode est obligatoire");
            Objects.requireNonNull(resultat, "Le resultat est obligatoire");
        }

        public boolean estSucces() {
            return resultat == Resultat.SUCCES;
        }
    }

    private static final List<Entree> ENTREES = new CopyOnWriteArrayList<>();

    private JournalAppels() {
    }

    public static void enregistrerSucces(String methode) {
        ENTREES.add(new Entree(methode, Resultat.SUCCES, null, null));
    }

    public static void enregistrerException(String methode, Throwable exception) {
        ENTREES.add(new Entree(
                methode,
                Resultat.EXCEPTION,
                exception.getClass().getSimpleName(),
                exception.getMessage()));
    }

    public static List<Entree> entries() {
        return List.copyOf(ENTREES);
    }

    public static void clear() {
        ENTREES.clear();
    }
}
