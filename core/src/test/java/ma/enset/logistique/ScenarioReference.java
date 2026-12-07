package ma.enset.logistique;

import ma.enset.logistique.model.Colis;
import ma.enset.logistique.model.Expedition;
import ma.enset.logistique.model.Site;
import ma.enset.logistique.model.Troncon;
import ma.enset.logistique.model.TypeSite;
import ma.enset.logistique.tarif.PolitiqueTarifaire;
import ma.enset.logistique.tarif.TarifExpress;
import ma.enset.logistique.tarif.TarifStandard;

/**
 * Donnees du scenario de reference Casablanca - Rabat - Kenitra, colis de 2 kg.
 */
public final class ScenarioReference {

    public static final Site CASABLANCA = new Site("CAS", "Casablanca", TypeSite.DEPOT);
    public static final Site RABAT = new Site("RAB", "Rabat", TypeSite.CENTRE_DE_TRI);
    public static final Site KENITRA = new Site("KEN", "Kenitra", TypeSite.POINT_RELAIS);
    public static final Colis COLIS_2KG = new Colis("COL-REF", 2);

    private ScenarioReference() {
    }

    public static Expedition expedition(PolitiqueTarifaire premiere, PolitiqueTarifaire seconde) {
        Expedition expedition = new Expedition(COLIS_2KG);
        expedition.ajouterTroncon(new Troncon(CASABLANCA, RABAT, 90, premiere));
        expedition.ajouterTroncon(new Troncon(RABAT, KENITRA, 45, seconde));
        return expedition;
    }

    public static Expedition expeditionStandard() {
        TarifStandard standard = new TarifStandard();
        return expedition(standard, standard);
    }

    public static Expedition expeditionExpress() {
        TarifExpress express = new TarifExpress();
        return expedition(express, express);
    }
}
