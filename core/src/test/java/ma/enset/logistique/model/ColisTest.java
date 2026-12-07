package ma.enset.logistique.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ColisTest {

    @Test
    void rejetteUneReferenceVide() {
        assertThatThrownBy(() -> new Colis(null, 2))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Colis("", 2))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Colis("   ", 2))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejetteUnPoidsNonStrictementPositifOuNonFini() {
        assertThatThrownBy(() -> new Colis("COL-1", 0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Colis("COL-1", -1))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Colis("COL-1", Double.NaN))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Colis("COL-1", Double.POSITIVE_INFINITY))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Colis("COL-1", Double.NEGATIVE_INFINITY))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void accepteUnColisValide() {
        Colis colis = new Colis("COL-1", 2);

        assertThat(colis.getReference()).isEqualTo("COL-1");
        assertThat(colis.getPoidsKg()).isEqualTo(2);
    }
}
