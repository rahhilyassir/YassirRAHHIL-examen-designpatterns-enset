package ma.enset.logistique.model;

import ma.enset.logistique.ScenarioReference;
import ma.enset.logistique.legacy.AncienCalculateurAdapter;
import ma.enset.logistique.tarif.OptionManutentionSpeciale;
import ma.enset.logistique.tarif.OptionSuiviRenforce;
import ma.enset.logistique.tarif.OptionTarifaire;
import ma.enset.logistique.tarif.TarifExpress;
import ma.enset.logistique.tarif.TarifStandard;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TronconOptionsTest {

    private final Troncon troncon = new Troncon(
            ScenarioReference.CASABLANCA, ScenarioReference.RABAT, 90, new TarifStandard());

    @Test
    void calculeLeScenarioAvecOptions() {
        Expedition expedition = ScenarioReference.expeditionStandard();
        Troncon premier = expedition.getTroncons().get(0);
        premier.ajouterOption(new OptionSuiviRenforce());
        premier.ajouterOption(new OptionManutentionSpeciale());

        assertThat(premier.cout(2)).isEqualByComparingTo("25.20");
        assertThat(expedition.estimerCout()).isEqualByComparingTo("36.80");
    }

    @Test
    void lesOptionsSeCumulentDansNimporteQuelOrdre() {
        Troncon suiviPuisManutention = new Troncon(
                ScenarioReference.CASABLANCA, ScenarioReference.RABAT, 90, new TarifStandard());
        suiviPuisManutention.ajouterOption(new OptionSuiviRenforce());
        suiviPuisManutention.ajouterOption(new OptionManutentionSpeciale());

        Troncon manutentionPuisSuivi = new Troncon(
                ScenarioReference.CASABLANCA, ScenarioReference.RABAT, 90, new TarifStandard());
        manutentionPuisSuivi.ajouterOption(new OptionManutentionSpeciale());
        manutentionPuisSuivi.ajouterOption(new OptionSuiviRenforce());

        assertThat(suiviPuisManutention.cout(2)).isEqualByComparingTo("25.20");
        assertThat(manutentionPuisSuivi.cout(2)).isEqualByComparingTo("25.20");
    }

    @Test
    void uneMemeOptionAjouteeDeuxFoisCompteDeuxFois() {
        troncon.ajouterOption(new OptionSuiviRenforce());
        troncon.ajouterOption(new OptionSuiviRenforce());

        assertThat(troncon.cout(2)).isEqualByComparingTo("21.20");
        assertThat(troncon.getOptions()).hasSize(2);
    }

    @Test
    void remplacerLaPolitiqueConserveLesOptions() {
        troncon.ajouterOption(new OptionSuiviRenforce());
        troncon.ajouterOption(new OptionManutentionSpeciale());

        troncon.remplacerPolitique(new TarifExpress());

        assertThat(troncon.cout(2)).isEqualByComparingTo("34.80");
        assertThat(troncon.getOptions()).hasSize(2);
        assertThat(troncon.getOptions().get(0).libelle()).isEqualTo("Suivi renforce");
    }

    @Test
    void lAdaptateurSeCombineAvecLesOptions() {
        Troncon adapte = new Troncon(
                ScenarioReference.CASABLANCA, ScenarioReference.RABAT, 90, new AncienCalculateurAdapter());
        adapte.ajouterOption(new OptionSuiviRenforce());
        adapte.ajouterOption(new OptionManutentionSpeciale());

        assertThat(adapte.cout(2)).isEqualByComparingTo("25.20");
    }

    @Test
    void laListeDesOptionsEstNonModifiable() {
        OptionTarifaire option = new OptionSuiviRenforce();

        assertThatThrownBy(() -> troncon.getOptions().add(option))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void rejetteUneOptionNulle() {
        assertThatThrownBy(() -> troncon.ajouterOption(null))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
