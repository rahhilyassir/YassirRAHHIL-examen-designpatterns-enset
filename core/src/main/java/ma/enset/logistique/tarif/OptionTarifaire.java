package ma.enset.logistique.tarif;

import java.math.BigDecimal;

/**
 * Pattern : Decorator — role : enveloppe une politique tarifaire et ajoute un
 * montant fixe au cout calcule.
 */
public abstract class OptionTarifaire implements PolitiqueTarifaire {

    private static final PolitiqueTarifaire SANS_BASE = (poids, distance) -> BigDecimal.ZERO;

    private final PolitiqueTarifaire politique;

    protected OptionTarifaire() {
        this(SANS_BASE);
    }

    protected OptionTarifaire(PolitiqueTarifaire politique) {
        if (politique == null) {
            throw new IllegalArgumentException("La politique a decorer est obligatoire");
        }
        this.politique = politique;
    }

    @Override
    public final BigDecimal calculer(double poidsKg, double distanceKm) {
        return politique.calculer(poidsKg, distanceKm).add(montant());
    }

    /**
     * Cree une copie de cette option qui decore la politique fournie.
     */
    public final OptionTarifaire appliquerSur(PolitiqueTarifaire base) {
        if (base == null) {
            throw new IllegalArgumentException("La politique a decorer est obligatoire");
        }
        return creer(base);
    }

    protected abstract OptionTarifaire creer(PolitiqueTarifaire base);

    public abstract BigDecimal montant();

    public abstract String libelle();
}
