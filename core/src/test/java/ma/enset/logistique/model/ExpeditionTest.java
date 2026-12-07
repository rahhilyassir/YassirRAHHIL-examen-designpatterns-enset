package ma.enset.logistique.model;

import ma.enset.logistique.exception.ItineraireInvalideException;
import ma.enset.logistique.tarif.PolitiqueTarifaire;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ExpeditionTest {

    private static final PolitiqueTarifaire POLITIQUE_ZERO = (poids, distance) -> BigDecimal.ZERO;

    private final Colis colis = new Colis("COL-1", 2);
    private final Site casablanca = new Site("CAS", "Casablanca", TypeSite.DEPOT);
    private final Site rabat = new Site("RAB", "Rabat", TypeSite.CENTRE_DE_TRI);
    private final Site kenitra = new Site("KEN", "Kenitra", TypeSite.POINT_RELAIS);

    private Troncon troncon(Site depart, Site arrivee, double distance) {
        return new Troncon(depart, arrivee, distance, POLITIQUE_ZERO);
    }

    @Test
    void unItineraireVideEstInvalide() {
        Expedition expedition = new Expedition(colis);

        assertThat(expedition.getTroncons()).isEmpty();
        assertThat(expedition.itineraireValide()).isFalse();
    }

    @Test
    void accepteUneChaineContinue() {
        Expedition expedition = new Expedition(colis);

        expedition.ajouterTroncon(troncon(casablanca, rabat, 90));
        expedition.ajouterTroncon(troncon(rabat, kenitra, 45));

        assertThat(expedition.getTroncons()).hasSize(2);
        assertThat(expedition.itineraireValide()).isTrue();
    }

    @Test
    void rejetteUneRuptureDeContinuiteSansModifierLItineraire() {
        Expedition expedition = new Expedition(colis);
        expedition.ajouterTroncon(troncon(casablanca, rabat, 90));

        assertThatThrownBy(() -> expedition.ajouterTroncon(troncon(kenitra, casablanca, 45)))
                .isInstanceOf(ItineraireInvalideException.class);

        assertThat(expedition.getTroncons()).hasSize(1);
        assertThat(expedition.getTroncons().get(0).getArrivee()).isEqualTo(rabat);
        assertThat(expedition.itineraireValide()).isTrue();
    }

    @Test
    void accepteUnTronconSurLeMemeSite() {
        Expedition expedition = new Expedition(colis);

        expedition.ajouterTroncon(troncon(casablanca, casablanca, 10));

        assertThat(expedition.itineraireValide()).isTrue();
    }

    @Test
    void rejetteUnTronconNul() {
        Expedition expedition = new Expedition(colis);

        assertThatThrownBy(() -> expedition.ajouterTroncon(null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void retireLeDernierTroncon() {
        Expedition expedition = new Expedition(colis);
        expedition.ajouterTroncon(troncon(casablanca, rabat, 90));
        expedition.ajouterTroncon(troncon(rabat, kenitra, 45));

        expedition.retirerDernierTroncon();

        assertThat(expedition.getTroncons()).hasSize(1);
        assertThat(expedition.getTroncons().get(0).getDepart()).isEqualTo(casablanca);
    }

    @Test
    void retirerSurUnItineraireVideEchoue() {
        Expedition expedition = new Expedition(colis);

        assertThatThrownBy(expedition::retirerDernierTroncon)
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void rejetteUnColisNul() {
        assertThatThrownBy(() -> new Expedition(null))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
