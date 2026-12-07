package ma.enset.logistique.tarif;

import java.math.BigDecimal;

/**
 * Option de suivi renforce : ajoute 3 DH au troncon.
 * Pattern : Decorator — role : option concrete cumulative.
 */
public final class OptionSuiviRenforce extends OptionTarifaire {

    private static final BigDecimal MONTANT = new BigDecimal("3");

    public OptionSuiviRenforce() {
        super();
    }

    private OptionSuiviRenforce(PolitiqueTarifaire base) {
        super(base);
    }

    @Override
    protected OptionTarifaire creer(PolitiqueTarifaire base) {
        return new OptionSuiviRenforce(base);
    }

    @Override
    public BigDecimal montant() {
        return MONTANT;
    }

    @Override
    public String libelle() {
        return "Suivi renforce";
    }
}
