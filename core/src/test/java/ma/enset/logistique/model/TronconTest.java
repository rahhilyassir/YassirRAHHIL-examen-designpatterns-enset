package ma.enset.logistique.model;

import ma.enset.logistique.tarif.PolitiqueTarifaire;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TronconTest {

    private static final PolitiqueTarifaire POLITIQUE_ZERO = (poids, distance) -> BigDecimal.ZERO;

    private final Site casablanca = new Site("CAS", "Casablanca", TypeSite.DEPOT);
    private final Site rabat = new Site("RAB", "Rabat", TypeSite.CENTRE_DE_TRI);

    @Test
    void rejetteDesSitesOuUnePolitiqueNuls() {
        assertThatThrownBy(() -> new Troncon(null, rabat, 90, POLITIQUE_ZERO))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Troncon(casablanca, null, 90, POLITIQUE_ZERO))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Troncon(casablanca, rabat, 90, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejetteUneDistanceNonStrictementPositiveOuNonFinie() {
        assertThatThrownBy(() -> new Troncon(casablanca, rabat, 0, POLITIQUE_ZERO))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Troncon(casablanca, rabat, -5, POLITIQUE_ZERO))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Troncon(casablanca, rabat, Double.NaN, POLITIQUE_ZERO))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Troncon(casablanca, rabat, Double.POSITIVE_INFINITY, POLITIQUE_ZERO))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Troncon(casablanca, rabat, Double.NEGATIVE_INFINITY, POLITIQUE_ZERO))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void accepteUnTronconValideEtRemplaceLaPolitique() {
        Troncon troncon = new Troncon(casablanca, rabat, 90, POLITIQUE_ZERO);
        PolitiqueTarifaire autrePolitique = (poids, distance) -> BigDecimal.ONE;

        troncon.remplacerPolitique(autrePolitique);

        assertThat(troncon.getDepart()).isEqualTo(casablanca);
        assertThat(troncon.getArrivee()).isEqualTo(rabat);
        assertThat(troncon.getDistanceKm()).isEqualTo(90);
        assertThat(troncon.getPolitiqueBase()).isSameAs(autrePolitique);
    }

    @Test
    void rejetteLeRemplacementParUnePolitiqueNulle() {
        Troncon troncon = new Troncon(casablanca, rabat, 90, POLITIQUE_ZERO);

        assertThatThrownBy(() -> troncon.remplacerPolitique(null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(troncon.getPolitiqueBase()).isSameAs(POLITIQUE_ZERO);
    }

    @Test
    void arronditLeCoutAScaleDeuxAvecHalfUp() {
        PolitiqueTarifaire politique = (poids, distance) -> new BigDecimal("10.125");
        Troncon troncon = new Troncon(casablanca, rabat, 90, politique);

        assertThat(troncon.cout(2)).isEqualTo(new BigDecimal("10.13"));
        assertThat(troncon.cout(2).scale()).isEqualTo(2);
    }

    @Test
    void unePolitiqueLocaleRemplaceLaPolitiqueDeBaseSansModifierTroncon() {
        Troncon troncon = new Troncon(casablanca, rabat, 90, POLITIQUE_ZERO);
        assertThat(troncon.cout(2)).isEqualByComparingTo("0.00");

        troncon.remplacerPolitique(new PolitiqueLocale());

        assertThat(troncon.cout(2)).isEqualByComparingTo("42.00");
    }

    private static final class PolitiqueLocale implements PolitiqueTarifaire {
        @Override
        public BigDecimal calculer(double poidsKg, double distanceKm) {
            return new BigDecimal("42");
        }
    }
}
