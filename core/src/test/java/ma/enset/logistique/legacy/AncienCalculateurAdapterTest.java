package ma.enset.logistique.legacy;

import ma.enset.logistique.ScenarioReference;
import ma.enset.logistique.model.Colis;
import ma.enset.logistique.model.Expedition;
import ma.enset.logistique.model.Site;
import ma.enset.logistique.model.Troncon;
import ma.enset.logistique.model.TypeSite;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AncienCalculateurAdapterTest {

    @Test
    void equivalenceAvecLeTarifStandardSurLeScenarioDeReference() {
        AncienCalculateurAdapter adaptateur = new AncienCalculateurAdapter();

        assertThat(new AncienCalculateur().prixCentimes(2000, 90)).isEqualTo(1520);
        assertThat(adaptateur.calculer(2, 90)).isEqualByComparingTo("15.20");
        assertThat(adaptateur.calculer(2, 45)).isEqualByComparingTo("11.60");
    }

    @Test
    void arronditLePoidsAuGrammeLePlusProche() {
        GrammesEnregistres calculateur = new GrammesEnregistres();
        AncienCalculateurAdapter adaptateur = new AncienCalculateurAdapter(calculateur);

        adaptateur.calculer(1.2345, 10);
        adaptateur.calculer(1.2344, 10);

        assertThat(calculateur.grammes).containsExactly(1235, 1234);
    }

    @Test
    void estUtilisableCommePolitiqueDeBaseDansUnTroncon() {
        Site depart = new Site("CAS", "Casablanca", TypeSite.DEPOT);
        Site arrivee = new Site("RAB", "Rabat", TypeSite.CENTRE_DE_TRI);
        Troncon troncon = new Troncon(depart, arrivee, 90, new AncienCalculateurAdapter());

        assertThat(troncon.cout(2)).isEqualByComparingTo("15.20");
    }

    @Test
    void calculeLeTotalDuScenarioDeReference() {
        AncienCalculateurAdapter adaptateur = new AncienCalculateurAdapter();
        Expedition expedition = ScenarioReference.expedition(adaptateur, adaptateur);

        assertThat(expedition.estimerCout()).isEqualByComparingTo("26.80");
    }

    @Test
    void refuseUnPoidsQuiDepasseLaCapaciteEntiereDesGrammes() {
        AncienCalculateurAdapter adaptateur = new AncienCalculateurAdapter();

        assertThatThrownBy(() -> adaptateur.calculer(3_000_000, 10))
                .isInstanceOf(ArithmeticException.class);
    }

    private static final class GrammesEnregistres extends AncienCalculateur {
        private final java.util.List<Integer> grammes = new java.util.ArrayList<>();

        @Override
        public int prixCentimes(int poidsGrammes, double distanceKm) {
            grammes.add(poidsGrammes);
            return 0;
        }
    }
}
