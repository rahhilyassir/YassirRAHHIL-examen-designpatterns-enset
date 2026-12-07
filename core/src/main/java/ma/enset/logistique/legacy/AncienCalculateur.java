package ma.enset.logistique.legacy;

/**
 * Ancien calculateur historique, conserve tel quel pour etre adapte au nouveau modele.
 * Le tarif est exprime en centimes : 500 + 8 par km + 0,15 par gramme.
 */
public class AncienCalculateur {

    public int prixCentimes(int poidsGrammes, double distanceKm) {
        double centimes = 500 + 8 * distanceKm + 0.15 * poidsGrammes;
        return (int) Math.round(centimes);
    }
}
