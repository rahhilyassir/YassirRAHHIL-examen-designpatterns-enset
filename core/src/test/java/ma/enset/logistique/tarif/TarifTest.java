package ma.enset.logistique.tarif;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TarifTest {

    @Test
    void appliqueLaFormuleStandard() {
        assertThat(new TarifStandard().calculer(2, 90)).isEqualByComparingTo("15.20");
        assertThat(new TarifStandard().calculer(2, 45)).isEqualByComparingTo("11.60");
    }

    @Test
    void appliqueLaFormuleExpress() {
        assertThat(new TarifExpress().calculer(2, 90)).isEqualByComparingTo("24.80");
        assertThat(new TarifExpress().calculer(2, 45)).isEqualByComparingTo("19.40");
    }
}
