package ma.enset.logistique.etat;

import ma.enset.logistique.model.Expedition;

/**
 * Pattern : State — role : encapsule le comportement autorise dans un etat
 * donne et decide de l'etat suivant.
 */
public interface EtatExpedition {

    String nom();

    CodeEtat code();

    /**
     * Tente d'expedier l'expedition et retourne le nouvel etat.
     */
    EtatExpedition expedier(Expedition expedition);

    /**
     * Tente de confirmer la livraison et retourne le nouvel etat.
     */
    EtatExpedition confirmerLivraison(Expedition expedition);

    boolean modificationItineraireAutorisee();
}
