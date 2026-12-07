package ma.enset.logistique.model;

/**
 * Colis transporte : une reference et un poids strictement positif.
 */
public final class Colis {

    private final String reference;
    private final double poidsKg;

    public Colis(String reference, double poidsKg) {
        if (reference == null || reference.isBlank()) {
            throw new IllegalArgumentException("La reference du colis est obligatoire");
        }
        if (!Double.isFinite(poidsKg) || poidsKg <= 0) {
            throw new IllegalArgumentException("Le poids du colis doit etre strictement positif");
        }
        this.reference = reference;
        this.poidsKg = poidsKg;
    }

    public String getReference() {
        return reference;
    }

    public double getPoidsKg() {
        return poidsKg;
    }

    @Override
    public String toString() {
        return reference + " (" + poidsKg + " kg)";
    }
}
