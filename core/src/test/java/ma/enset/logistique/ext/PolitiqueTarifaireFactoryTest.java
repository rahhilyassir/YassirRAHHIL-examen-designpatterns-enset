package ma.enset.logistique.ext;

import ma.enset.logistique.legacy.AncienCalculateurAdapter;
import ma.enset.logistique.tarif.OptionManutentionSpeciale;
import ma.enset.logistique.tarif.OptionSuiviRenforce;
import ma.enset.logistique.tarif.TarifExpress;
import ma.enset.logistique.tarif.TarifStandard;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PolitiqueTarifaireFactoryTest {

    @Test
    void creeLesPolitiquesParCode() {
        assertThat(PolitiqueTarifaireFactory.creerPolitique("STANDARD"))
                .isInstanceOf(TarifStandard.class)
                .satisfies(politique -> assertThat(politique.calculer(2, 90))
                        .isEqualByComparingTo("15.20"));
        assertThat(PolitiqueTarifaireFactory.creerPolitique("express"))
                .isInstanceOf(TarifExpress.class);
        assertThat(PolitiqueTarifaireFactory.creerPolitique(" Legacy "))
                .isInstanceOf(AncienCalculateurAdapter.class);
    }

    @Test
    void creeLesOptionsParCode() {
        assertThat(PolitiqueTarifaireFactory.creerOption("SUIVI"))
                .isInstanceOf(OptionSuiviRenforce.class)
                .satisfies(option -> assertThat(option.montant()).isEqualByComparingTo("3"));
        assertThat(PolitiqueTarifaireFactory.creerOption("manutention"))
                .isInstanceOf(OptionManutentionSpeciale.class);
    }

    @Test
    void rejetteUnCodeInconnuOuVide() {
        assertThatThrownBy(() -> PolitiqueTarifaireFactory.creerPolitique("INCONNU"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> PolitiqueTarifaireFactory.creerPolitique("SUIVI"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> PolitiqueTarifaireFactory.creerPolitique(" "))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> PolitiqueTarifaireFactory.creerOption("STANDARD"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
