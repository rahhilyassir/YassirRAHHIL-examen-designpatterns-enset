package ma.enset.logistique.tarif;

import java.math.BigDecimal;

/**
 * Tarif standard : 5 DH fixes + 0,08 DH par km + 1,50 DH par kg.
 * Pattern : Strategy — role : implementation de la politique standard.
 */
public final class TarifStandard implements PolitiqueTarifaire {

    private static final BigDecimal FIXE = new BigDecimal("5");
    private static final BigDecimal PAR_KM = new BigDecimal("0.08");
    private static final BigDecimal PAR_KG = new BigDecimal("1.50");

    @Override
    public BigDecimal calculer(double poidsKg, double distanceKm) {
        return FIXE
                .add(PAR_KM.multiply(BigDecimal.valueOf(distanceKm)))
                .add(PAR_KG.multiply(BigDecimal.valueOf(poidsKg)));
    }
}
