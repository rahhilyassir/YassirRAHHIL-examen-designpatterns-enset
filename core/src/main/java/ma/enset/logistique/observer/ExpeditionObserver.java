package ma.enset.logistique.observer;

/**
 * Pattern : Observer — role : recoit les evenements de changement d'etat
 * d'une expedition a laquelle il est abonne.
 */
public interface ExpeditionObserver {

    void recevoir(EvenementExpedition evenement);
}
