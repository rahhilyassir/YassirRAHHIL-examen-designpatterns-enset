package ma.enset.logistique.ext;

import ma.enset.logistique.model.Colis;
import ma.enset.logistique.model.Expedition;
import ma.enset.logistique.model.Site;
import ma.enset.logistique.model.Troncon;
import ma.enset.logistique.tarif.PolitiqueTarifaire;

import java.util.ArrayList;
import java.util.List;

/**
 * Pattern : Builder — role : construit une expedition validee avec son itineraire.
 */
public final class ExpeditionBuilder {

    private String reference;
    private double poidsKg;
    private boolean colisDefini;
    private Site siteCourant;
    private final List<Troncon> troncons = new ArrayList<>();

    public ExpeditionBuilder colis(String reference, double poidsKg) {
        this.reference = reference;
        this.poidsKg = poidsKg;
        this.colisDefini = true;
        return this;
    }

    public ExpeditionBuilder depart(Site site) {
        if (site == null) {
            throw new IllegalArgumentException("Le site de depart est obligatoire");
        }
        this.siteCourant = site;
        return this;
    }

    public ExpeditionBuilder etape(Site arrivee, double distanceKm, PolitiqueTarifaire politique) {
        if (siteCourant == null) {
            throw new IllegalStateException("Le site de depart doit etre defini avant la premiere etape");
        }
        troncons.add(new Troncon(siteCourant, arrivee, distanceKm, politique));
        siteCourant = arrivee;
        return this;
    }

    public Expedition construire() {
        if (!colisDefini) {
            throw new IllegalStateException("Le colis doit etre defini avant la construction");
        }
        if (troncons.isEmpty()) {
            throw new IllegalStateException("L'itineraire doit contenir au moins un troncon");
        }
        Expedition expedition = new Expedition(new Colis(reference, poidsKg));
        for (Troncon troncon : troncons) {
            expedition.ajouterTroncon(troncon);
        }
        return expedition;
    }
}
