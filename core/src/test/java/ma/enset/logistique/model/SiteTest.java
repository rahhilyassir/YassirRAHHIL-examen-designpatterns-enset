package ma.enset.logistique.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SiteTest {

    @Test
    void rejetteUnCodeOuUnNomVide() {
        assertThatThrownBy(() -> new Site(null, "Casablanca", TypeSite.DEPOT))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Site("", "Casablanca", TypeSite.DEPOT))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Site("  ", "Casablanca", TypeSite.DEPOT))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Site("CAS", null, TypeSite.DEPOT))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Site("CAS", "   ", TypeSite.DEPOT))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejetteUnTypeNul() {
        assertThatThrownBy(() -> new Site("CAS", "Casablanca", null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void accepteUnSiteValide() {
        Site site = new Site("CAS", "Casablanca", TypeSite.DEPOT);

        assertThat(site.getCode()).isEqualTo("CAS");
        assertThat(site.getNom()).isEqualTo("Casablanca");
        assertThat(site.getType()).isEqualTo(TypeSite.DEPOT);
    }

    @Test
    void egaliteParCode() {
        Site depot = new Site("CAS", "Casablanca", TypeSite.DEPOT);
        Site memeCode = new Site("CAS", "Casablanca Centre", TypeSite.CENTRE_DE_TRI);
        Site autreCode = new Site("RAB", "Rabat", TypeSite.CENTRE_DE_TRI);

        assertThat(depot).isEqualTo(memeCode);
        assertThat(depot).hasSameHashCodeAs(memeCode);
        assertThat(depot).isNotEqualTo(autreCode);
    }
}
