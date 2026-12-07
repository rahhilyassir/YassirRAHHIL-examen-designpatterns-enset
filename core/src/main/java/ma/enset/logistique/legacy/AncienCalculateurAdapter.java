package ma.enset.logistique.legacy;

import ma.enset.logistique.tarif.PolitiqueTarifaire;

import java.math.BigDecimal;

/**
 * Pattern : Adapter — role : expose l'ancien calculateur en centimes comme
 * une PolitiqueTarifaire dont le cout est exprime en dirhams.
 */
public final class AncienCalculateurAdapter implements PolitiqueTarifaire {

    private final AncienCalculateur calculateur;

    public AncienCalculateurAdapter() {
        this(new AncienCalculateur());
    }

    public AncienCalculateurAdapter(AncienCalculateur calculateur) {
        if (calculateur == null) {
            throw new IllegalArgumentException("L'ancien calculateur est obligatoire");
        }
        this.calculateur = calculateur;
    }

    @Override
    public BigDecimal calculer(double poidsKg, double distanceKm) {
        int grammes = Math.toIntExact(Math.round(poidsKg * 1000));
        int centimes = calculateur.prixCentimes(grammes, distanceKm);
        return BigDecimal.valueOf(centimes).movePointLeft(2);
    }
}
