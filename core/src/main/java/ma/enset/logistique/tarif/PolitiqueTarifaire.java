package ma.enset.logistique.tarif;

import java.math.BigDecimal;

/**
 * Pattern : Strategy — role : encapsule une politique de calcul interchangeable
 * sans modifier les troncons qui l'utilisent.
 */
public interface PolitiqueTarifaire {

    BigDecimal calculer(double poidsKg, double distanceKm);
}
