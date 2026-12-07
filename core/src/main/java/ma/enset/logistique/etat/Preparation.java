package ma.enset.logistique.etat;

import ma.enset.logistique.exception.ItineraireInvalideException;
import ma.enset.logistique.exception.TransitionInterditeException;
import ma.enset.logistique.model.Expedition;

/**
 * Etat initial : l'itineraire peut encore etre modifie et l'expedition peut partir.
 * Pattern : State — role : comportements de l'etat Preparation.
 */
public final class Preparation implements EtatExpedition {

    @Override
    public String nom() {
        return "Préparation";
    }

    @Override
    public CodeEtat code() {
        return CodeEtat.PREPARATION;
    }

    @Override
    public EtatExpedition expedier(Expedition expedition) {
        if (!expedition.itineraireValide()) {
            throw new ItineraireInvalideException("L'itineraire est vide ou discontinu");
        }
        return new EnTransit();
    }

    @Override
    public EtatExpedition confirmerLivraison(Expedition expedition) {
        throw new TransitionInterditeException("La livraison ne peut pas etre confirmee en Preparation");
    }

    @Override
    public boolean modificationItineraireAutorisee() {
        return true;
    }
}
