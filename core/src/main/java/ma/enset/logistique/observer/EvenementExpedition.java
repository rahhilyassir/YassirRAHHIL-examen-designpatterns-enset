package ma.enset.logistique.observer;

import ma.enset.logistique.model.Expedition;

import java.time.Instant;
import java.util.Objects;

/**
 * Evenement diffuse apres un changement d'etat reussi d'une expedition.
 */
public record EvenementExpedition(
        Expedition expedition,
        String ancienEtat,
        String nouvelEtat,
        Instant horodatage) {

    public EvenementExpedition {
        Objects.requireNonNull(expedition, "L'expedition est obligatoire");
        Objects.requireNonNull(ancienEtat, "L'ancien etat est obligatoire");
        Objects.requireNonNull(nouvelEtat, "Le nouvel etat est obligatoire");
        Objects.requireNonNull(horodatage, "L'horodatage est obligatoire");
    }
}
