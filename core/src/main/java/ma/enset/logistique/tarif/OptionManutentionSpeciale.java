package ma.enset.logistique.tarif;

import java.math.BigDecimal;

/**
 * Option de manutention speciale : ajoute 7 DH au troncon.
 * Pattern : Decorator — role : option concrete cumulative.
 */
public final class OptionManutentionSpeciale extends OptionTarifaire {

    private static final BigDecimal MONTANT = new BigDecimal("7");

    public OptionManutentionSpeciale() {
        super();
    }

    private OptionManutentionSpeciale(PolitiqueTarifaire base) {
        super(base);
    }

    @Override
    protected OptionTarifaire creer(PolitiqueTarifaire base) {
        return new OptionManutentionSpeciale(base);
    }

    @Override
    public BigDecimal montant() {
        return MONTANT;
    }

    @Override
    public String libelle() {
        return "Manutention speciale";
    }
}
