package ma.enset.logistique.model;

import ma.enset.logistique.ScenarioReference;
import ma.enset.logistique.exception.ItineraireInvalideException;
import ma.enset.logistique.tarif.PolitiqueTarifaire;
import ma.enset.logistique.tarif.TarifExpress;
import ma.enset.logistique.tarif.TarifStandard;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ExpeditionCoutTest {

    @Test
    void calculeLeScenarioStandard() {
        Expedition expedition = ScenarioReference.expeditionStandard();

        assertThat(expedition.getTroncons().get(0).cout(2)).isEqualByComparingTo("15.20");
        assertThat(expedition.getTroncons().get(1).cout(2)).isEqualByComparingTo("11.60");
        assertThat(expedition.estimerCout()).isEqualByComparingTo("26.80");
        assertThat(expedition.estimerCout().scale()).isEqualTo(2);
    }

    @Test
    void calculeLeScenarioExpress() {
        Expedition expedition = ScenarioReference.expeditionExpress();

        assertThat(expedition.getTroncons().get(0).cout(2)).isEqualByComparingTo("24.80");
        assertThat(expedition.getTroncons().get(1).cout(2)).isEqualByComparingTo("19.40");
        assertThat(expedition.estimerCout()).isEqualByComparingTo("44.20");
    }

    @Test
    void additionneDesPolitiquesMixtes() {
        Expedition expedition = ScenarioReference.expedition(new TarifStandard(), new TarifExpress());

        assertThat(expedition.estimerCout()).isEqualByComparingTo("34.60");
    }

    @Test
    void refuseUnItineraireVide() {
        Expedition expedition = new Expedition(ScenarioReference.COLIS_2KG);

        assertThatThrownBy(expedition::estimerCout)
                .isInstanceOf(ItineraireInvalideException.class);
    }

    @Test
    void arronditLeTotalAScaleDeux() {
        Site depart = new Site("A", "A", TypeSite.DEPOT);
        Site arrivee = new Site("B", "B", TypeSite.POINT_RELAIS);
        PolitiqueTarifaire politique = (poids, distance) -> new BigDecimal("10.125");
        Expedition expedition = new Expedition(new Colis("COL-R", 1));
        expedition.ajouterTroncon(new Troncon(depart, arrivee, 1, politique));

        assertThat(expedition.estimerCout()).isEqualTo(new BigDecimal("10.13"));
        assertThat(expedition.estimerCout().scale()).isEqualTo(2);
    }
}
