package ma.enset.logistique.model;

import ma.enset.logistique.tarif.OptionTarifaire;
import ma.enset.logistique.tarif.PolitiqueTarifaire;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Etape de transport entre deux sites, avec une distance, une politique tarifaire
 * de base et une liste ordonnee d'options cumulatives.
 * Pattern : Strategy — role : delegue le cout de base a une politique interchangeable.
 * Pattern : Decorator — role : empile les options autour de la politique de base.
 */
public final class Troncon {

    private final Site depart;
    private final Site arrivee;
    private final double distanceKm;
    private PolitiqueTarifaire politiqueBase;
    private final List<OptionTarifaire> options = new ArrayList<>();

    public Troncon(Site depart, Site arrivee, double distanceKm, PolitiqueTarifaire politiqueBase) {
        if (depart == null) {
            throw new IllegalArgumentException("Le site de depart est obligatoire");
        }
        if (arrivee == null) {
            throw new IllegalArgumentException("Le site d'arrivee est obligatoire");
        }
        if (!Double.isFinite(distanceKm) || distanceKm <= 0) {
            throw new IllegalArgumentException("La distance doit etre strictement positive");
        }
        if (politiqueBase == null) {
            throw new IllegalArgumentException("La politique tarifaire est obligatoire");
        }
        this.depart = depart;
        this.arrivee = arrivee;
        this.distanceKm = distanceKm;
        this.politiqueBase = politiqueBase;
    }

    public Site getDepart() {
        return depart;
    }

    public Site getArrivee() {
        return arrivee;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public PolitiqueTarifaire getPolitiqueBase() {
        return politiqueBase;
    }

    public List<OptionTarifaire> getOptions() {
        return Collections.unmodifiableList(options);
    }

    /**
     * Ajoute une option cumulative a la suite des options existantes.
     */
    public void ajouterOption(OptionTarifaire option) {
        if (option == null) {
            throw new IllegalArgumentException("L'option tarifaire est obligatoire");
        }
        options.add(option);
    }

    /**
     * Cout du troncon pour un poids donne, options comprises, arrondi a deux decimales (HALF_UP).
     */
    public BigDecimal cout(double poidsKg) {
        PolitiqueTarifaire effective = politiqueBase;
        for (OptionTarifaire option : options) {
            effective = option.appliquerSur(effective);
        }
        return effective.calculer(poidsKg, distanceKm)
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Remplace la politique de base sans toucher aux options deja ajoutees.
     */
    public void remplacerPolitique(PolitiqueTarifaire nouvellePolitique) {
        if (nouvellePolitique == null) {
            throw new IllegalArgumentException("La politique tarifaire est obligatoire");
        }
        this.politiqueBase = nouvellePolitique;
    }

    @Override
    public String toString() {
        return depart.getCode() + " -> " + arrivee.getCode() + " (" + distanceKm + " km)";
    }
}
