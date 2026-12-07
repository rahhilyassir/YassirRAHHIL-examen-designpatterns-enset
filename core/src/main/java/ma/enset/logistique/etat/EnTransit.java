package ma.enset.logistique.etat;

import ma.enset.logistique.exception.TransitionInterditeException;
import ma.enset.logistique.model.Expedition;

/**
 * Etat de transit : l'itineraire est fige, seule la livraison peut etre confirmee.
 * Pattern : State — role : comportements de l'etat En transit.
 */
public final class EnTransit implements EtatExpedition {

    @Override
    public String nom() {
        return "En transit";
    }

    @Override
    public CodeEtat code() {
        return CodeEtat.EN_TRANSIT;
    }

    @Override
    public EtatExpedition expedier(Expedition expedition) {
        throw new TransitionInterditeException("L'expedition est deja en transit");
    }

    @Override
    public EtatExpedition confirmerLivraison(Expedition expedition) {
        return new Livree();
    }

    @Override
    public boolean modificationItineraireAutorisee() {
        return false;
    }
}
