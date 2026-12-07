package ma.enset.logistique.ext;

import ma.enset.logistique.ScenarioReference;
import ma.enset.logistique.model.Expedition;
import ma.enset.logistique.tarif.TarifStandard;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ExpeditionBuilderTest {

    @Test
    void construitLeScenarioDeReference() {
        Expedition expedition = new ExpeditionBuilder()
                .colis("COL-BUILD", 2)
                .depart(ScenarioReference.CASABLANCA)
                .etape(ScenarioReference.RABAT, 90, new TarifStandard())
                .etape(ScenarioReference.KENITRA, 45, new TarifStandard())
                .construire();

        assertThat(expedition.getColis().getReference()).isEqualTo("COL-BUILD");
        assertThat(expedition.getTroncons()).hasSize(2);
        assertThat(expedition.itineraireValide()).isTrue();
        assertThat(expedition.estimerCout()).isEqualByComparingTo("26.80");
    }

    @Test
    void refuseUneEtapeSansSiteDeDepart() {
        ExpeditionBuilder builder = new ExpeditionBuilder().colis("COL-1", 2);

        assertThatThrownBy(() -> builder.etape(ScenarioReference.RABAT, 90, new TarifStandard()))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void refuseUneConstructionSansColis() {
        ExpeditionBuilder builder = new ExpeditionBuilder()
                .depart(ScenarioReference.CASABLANCA)
                .etape(ScenarioReference.RABAT, 90, new TarifStandard());

        assertThatThrownBy(builder::construire)
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void refuseUneConstructionSansItineraire() {
        ExpeditionBuilder builder = new ExpeditionBuilder().colis("COL-1", 2);

        assertThatThrownBy(builder::construire)
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void valideLePoidsALaConstruction() {
        ExpeditionBuilder builder = new ExpeditionBuilder()
                .colis("COL-1", 0)
                .depart(ScenarioReference.CASABLANCA)
                .etape(ScenarioReference.RABAT, 90, new TarifStandard());

        assertThatThrownBy(builder::construire)
                .isInstanceOf(IllegalArgumentException.class);
    }
}
