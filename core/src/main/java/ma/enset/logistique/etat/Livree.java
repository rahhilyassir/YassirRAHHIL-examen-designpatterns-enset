package ma.enset.logistique.etat;

import ma.enset.logistique.exception.TransitionInterditeException;
import ma.enset.logistique.model.Expedition;

/**
 * Etat final : aucune transition ni modification d'itineraire n'est possible.
 * Pattern : State — role : comportements de l'etat Livree.
 */
public final class Livree implements EtatExpedition {

    @Override
    public String nom() {
        return "Livrée";
    }

    @Override
    public CodeEtat code() {
        return CodeEtat.LIVREE;
    }

    @Override
    public EtatExpedition expedier(Expedition expedition) {
        throw new TransitionInterditeException("L'expedition est deja livree");
    }

    @Override
    public EtatExpedition confirmerLivraison(Expedition expedition) {
        throw new TransitionInterditeException("La livraison est deja confirmee");
    }

    @Override
    public boolean modificationItineraireAutorisee() {
        return false;
    }
}
