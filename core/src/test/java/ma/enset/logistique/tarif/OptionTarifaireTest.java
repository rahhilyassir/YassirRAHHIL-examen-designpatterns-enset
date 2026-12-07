package ma.enset.logistique.tarif;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class OptionTarifaireTest {

    @Test
    void ajouteUnMontantFixeAuCoutDeBase() {
        PolitiqueTarifaire standard = new TarifStandard();

        assertThat(new OptionSuiviRenforce().appliquerSur(standard).calculer(2, 90))
                .isEqualByComparingTo("18.20");
        assertThat(new OptionManutentionSpeciale().appliquerSur(standard).calculer(2, 90))
                .isEqualByComparingTo("22.20");
    }

    @Test
    void uneOptionSeuleCouteSonMontant() {
        assertThat(new OptionSuiviRenforce().calculer(2, 90)).isEqualByComparingTo("3");
        assertThat(new OptionManutentionSpeciale().calculer(2, 90)).isEqualByComparingTo("7");
    }

    @Test
    void exposeSonLibelle() {
        assertThat(new OptionSuiviRenforce().libelle()).isEqualTo("Suivi renforce");
        assertThat(new OptionManutentionSpeciale().libelle()).isEqualTo("Manutention speciale");
    }
}
