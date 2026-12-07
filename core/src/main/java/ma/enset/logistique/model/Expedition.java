package ma.enset.logistique.model;

import ma.enset.logistique.etat.CodeEtat;
import ma.enset.logistique.etat.EtatExpedition;
import ma.enset.logistique.etat.Preparation;
import ma.enset.logistique.exception.ItineraireInvalideException;
import ma.enset.logistique.exception.TransitionInterditeException;
import ma.enset.logistique.observer.EvenementExpedition;
import ma.enset.logistique.observer.ExpeditionObserver;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Expedition d'un colis sur un itineraire ordonne de troncons.
 * Pattern : State — role : delegue les transitions a l'etat courant.
 * Pattern : Observer — role : notifie les abonnes apres chaque transition reussie.
 * Les transitions, les modifications d'itineraire et les abonnements sont synchronises.
 */
public final class Expedition {

    private final Colis colis;
    private final List<Troncon> troncons = new ArrayList<>();
    private final CopyOnWriteArrayList<ExpeditionObserver> observateurs = new CopyOnWriteArrayList<>();
    private EtatExpedition etat = new Preparation();

    public Expedition(Colis colis) {
        if (colis == null) {
            throw new IllegalArgumentException("Le colis est obligatoire");
        }
        this.colis = colis;
    }

    public Colis getColis() {
        return colis;
    }

    public List<Troncon> getTroncons() {
        return Collections.unmodifiableList(troncons);
    }

    public EtatExpedition getEtat() {
        return etat;
    }

    public String nomEtat() {
        return etat.nom();
    }

    public CodeEtat codeEtat() {
        return etat.code();
    }

    public List<ExpeditionObserver> getObservateurs() {
        return List.copyOf(observateurs);
    }

    /**
     * Abonne un observateur. Un meme observateur n'est enregistre qu'une fois.
     */
    public synchronized void abonner(ExpeditionObserver observateur) {
        if (observateur == null) {
            throw new IllegalArgumentException("L'observateur est obligatoire");
        }
        for (ExpeditionObserver existant : observateurs) {
            if (existant == observateur) {
                return;
            }
        }
        observateurs.add(observateur);
    }

    /**
     * Desabonne un observateur ; un observateur inconnu est ignore.
     */
    public synchronized void desabonner(ExpeditionObserver observateur) {
        if (observateur == null) {
            return;
        }
        observateurs.removeIf(existant -> existant == observateur);
    }

    /**
     * Ajoute un troncon en verifiant que l'etat l'autorise et que la continuite est respectee.
     */
    public synchronized void ajouterTroncon(Troncon troncon) {
        verifierModificationItineraireAutorisee();
        if (troncon == null) {
            throw new IllegalArgumentException("Le troncon est obligatoire");
        }
        if (!troncons.isEmpty()) {
            Troncon precedent = troncons.get(troncons.size() - 1);
            if (!precedent.getArrivee().equals(troncon.getDepart())) {
                throw new ItineraireInvalideException(
                        "Le troncon doit partir du site d'arrivee du troncon precedent");
            }
        }
        troncons.add(troncon);
    }

    /**
     * Retire le dernier troncon de l'itineraire.
     */
    public synchronized void retirerDernierTroncon() {
        verifierModificationItineraireAutorisee();
        if (troncons.isEmpty()) {
            throw new IllegalStateException("L'itineraire ne contient aucun troncon");
        }
        troncons.remove(troncons.size() - 1);
    }

    /**
     * Fait passer l'expedition en transit si l'itineraire est valide.
     */
    public synchronized void expedier() {
        EtatExpedition precedent = etat;
        EtatExpedition suivant = etat.expedier(this);
        etat = suivant;
        notifierChangement(precedent, suivant);
    }

    /**
     * Confirme la livraison lorsque l'expedition est en transit.
     */
    public synchronized void confirmerLivraison() {
        EtatExpedition precedent = etat;
        EtatExpedition suivant = etat.confirmerLivraison(this);
        etat = suivant;
        notifierChangement(precedent, suivant);
    }

    private void notifierChangement(EtatExpedition precedent, EtatExpedition suivant) {
        EvenementExpedition evenement = new EvenementExpedition(
                this, precedent.nom(), suivant.nom(), Instant.now());
        for (ExpeditionObserver observateur : observateurs) {
            try {
                observateur.recevoir(evenement);
            } catch (RuntimeException ex) {
                System.err.println("[OBSERVATEUR] " + observateur.getClass().getSimpleName()
                        + " a echoue : " + ex);
            }
        }
    }

    private void verifierModificationItineraireAutorisee() {
        if (!etat.modificationItineraireAutorisee()) {
            throw new TransitionInterditeException(
                    "L'itineraire ne peut plus etre modifie dans l'etat " + etat.nom());
        }
    }

    /**
     * Un itineraire est valide s'il contient au moins un troncon et si les sites
     * d'arrivee et de depart se suivent.
     */
    public boolean itineraireValide() {
        if (troncons.isEmpty()) {
            return false;
        }
        for (int i = 1; i < troncons.size(); i++) {
            if (!troncons.get(i - 1).getArrivee().equals(troncons.get(i).getDepart())) {
                return false;
            }
        }
        return true;
    }

    /**
     * Cout total de l'expedition : somme des couts des troncons, arrondie a deux decimales.
     */
    public BigDecimal estimerCout() {
        if (!itineraireValide()) {
            throw new ItineraireInvalideException("L'itineraire est vide ou discontinu");
        }
        BigDecimal total = BigDecimal.ZERO;
        for (Troncon troncon : troncons) {
            total = total.add(troncon.cout(colis.getPoidsKg()));
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }
}
