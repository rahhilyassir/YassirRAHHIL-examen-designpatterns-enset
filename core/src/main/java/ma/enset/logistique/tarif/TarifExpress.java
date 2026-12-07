package ma.enset.logistique.tarif;

import java.math.BigDecimal;

/**
 * Tarif express : 10 DH fixes + 0,12 DH par km + 2 DH par kg.
 * Pattern : Strategy — role : implementation de la politique express.
 */
public final class TarifExpress implements PolitiqueTarifaire {

    private static final BigDecimal FIXE = new BigDecimal("10");
    private static final BigDecimal PAR_KM = new BigDecimal("0.12");
    private static final BigDecimal PAR_KG = new BigDecimal("2");

    @Override
    public BigDecimal calculer(double poidsKg, double distanceKm) {
        return FIXE
                .add(PAR_KM.multiply(BigDecimal.valueOf(distanceKm)))
                .add(PAR_KG.multiply(BigDecimal.valueOf(poidsKg)));
    }
}
