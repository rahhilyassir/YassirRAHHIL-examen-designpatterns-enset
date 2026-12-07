package ma.enset.logistique.ext;

import ma.enset.logistique.etat.CodeEtat;
import ma.enset.logistique.model.Colis;
import ma.enset.logistique.model.Expedition;
import ma.enset.logistique.model.Site;
import ma.enset.logistique.model.Troncon;
import ma.enset.logistique.model.TypeSite;
import ma.enset.logistique.observer.ExpeditionObserver;
import ma.enset.logistique.tarif.OptionTarifaire;
import ma.enset.logistique.tarif.PolitiqueTarifaire;

import java.math.BigDecimal;
import java.util.List;

/**
 * Pattern : Facade — role : expose les cas d'utilisation de l'application a l'interface graphique.
 */
public final class ExpeditionService {

    public Expedition creer(String reference, double poidsKg) {
        return new Expedition(new Colis(reference, poidsKg));
    }

    public Site creerSite(String code, String nom, TypeSite type) {
        return new Site(code, nom, type);
    }

    public void ajouterTroncon(Expedition expedition, Site depart, Site arrivee,
                               double distanceKm, PolitiqueTarifaire politique) {
        expedition.ajouterTroncon(new Troncon(depart, arrivee, distanceKm, politique));
    }

    public void retirerDernierTroncon(Expedition expedition) {
        expedition.retirerDernierTroncon();
    }

    public void ajouterOption(Troncon troncon, OptionTarifaire option) {
        troncon.ajouterOption(option);
    }

    public void remplacerPolitique(Troncon troncon, PolitiqueTarifaire politique) {
        troncon.remplacerPolitique(politique);
    }

    public BigDecimal estimer(Expedition expedition) {
        return expedition.estimerCout();
    }

    public BigDecimal coutTroncon(Troncon troncon, double poidsKg) {
        return troncon.cout(poidsKg);
    }

    public void expedier(Expedition expedition) {
        expedition.expedier();
    }

    public void confirmer(Expedition expedition) {
        expedition.confirmerLivraison();
    }

    public void abonner(Expedition expedition, ExpeditionObserver observateur) {
        expedition.abonner(observateur);
    }

    public void desabonner(Expedition expedition, ExpeditionObserver observateur) {
        expedition.desabonner(observateur);
    }

    public String etat(Expedition expedition) {
        return expedition.nomEtat();
    }

    public CodeEtat codeEtat(Expedition expedition) {
        return expedition.codeEtat();
    }

    public List<Troncon> troncons(Expedition expedition) {
        return expedition.getTroncons();
    }

    public String reference(Expedition expedition) {
        return expedition.getColis().getReference();
    }

    public double poids(Expedition expedition) {
        return expedition.getColis().getPoidsKg();
    }
}
