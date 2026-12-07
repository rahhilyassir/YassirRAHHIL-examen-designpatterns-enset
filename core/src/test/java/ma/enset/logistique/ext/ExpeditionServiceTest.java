package ma.enset.logistique.ext;

import ma.enset.logistique.ScenarioReference;
import ma.enset.logistique.exception.TransitionInterditeException;
import ma.enset.logistique.model.Expedition;
import ma.enset.logistique.model.Troncon;
import ma.enset.logistique.observer.TableauDeBord;
import ma.enset.logistique.securite.AccesRefuseException;
import ma.enset.logistique.securite.ContexteSecurite;
import ma.enset.logistique.securite.Role;
import ma.enset.logistique.securite.Utilisateur;
import ma.enset.logistique.tarif.OptionManutentionSpeciale;
import ma.enset.logistique.tarif.OptionSuiviRenforce;
import ma.enset.logistique.tarif.TarifExpress;
import ma.enset.logistique.tarif.TarifStandard;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ExpeditionServiceTest {

    private final ExpeditionService service = new ExpeditionService();

    @BeforeEach
    void connecterUnAgent() {
        ContexteSecurite.connecter(new Utilisateur("agent-test", Role.AGENT));
    }

    @AfterEach
    void nettoyerLeContexte() {
        ContexteSecurite.clear();
    }

    @Test
    void exposeLaCreationEtLeCout() {
        Expedition expedition = service.creer("COL-SERVICE", 2);
        service.ajouterTroncon(expedition, ScenarioReference.CASABLANCA,
                ScenarioReference.RABAT, 90, new TarifStandard());
        service.ajouterTroncon(expedition, ScenarioReference.RABAT,
                ScenarioReference.KENITRA, 45, new TarifStandard());

        assertThat(service.reference(expedition)).isEqualTo("COL-SERVICE");
        assertThat(service.poids(expedition)).isEqualTo(2);
        assertThat(service.troncons(expedition)).hasSize(2);
        assertThat(service.estimer(expedition)).isEqualByComparingTo("26.80");
    }

    @Test
    void exposeLesOptionsEtLeRemplacementDePolitique() {
        Expedition expedition = service.creer("COL-SERVICE", 2);
        service.ajouterTroncon(expedition, ScenarioReference.CASABLANCA,
                ScenarioReference.RABAT, 90, new TarifStandard());
        Troncon troncon = service.troncons(expedition).get(0);

        service.ajouterOption(troncon, new OptionSuiviRenforce());
        service.ajouterOption(troncon, new OptionManutentionSpeciale());
        assertThat(service.coutTroncon(troncon, 2)).isEqualByComparingTo("25.20");

        service.remplacerPolitique(troncon, new TarifExpress());
        assertThat(service.coutTroncon(troncon, 2)).isEqualByComparingTo("34.80");
        assertThat(troncon.getOptions()).hasSize(2);
    }

    @Test
    void exposeLesTransitionsEtLesObservateurs() {
        Expedition expedition = service.creer("COL-SERVICE", 2);
        service.ajouterTroncon(expedition, ScenarioReference.CASABLANCA,
                ScenarioReference.RABAT, 90, new TarifStandard());
        TableauDeBord tableau = new TableauDeBord();
        service.abonner(expedition, tableau);

        service.expedier(expedition);
        service.confirmer(expedition);

        assertThat(service.etat(expedition)).isEqualTo("Livrée");
        assertThat(tableau.nombreEvenements()).isEqualTo(2);
    }

    @Test
    void laFacadeConserveLeControleDAcces() {
        ContexteSecurite.clear();
        Expedition expedition = service.creer("COL-SERVICE", 2);
        service.ajouterTroncon(expedition, ScenarioReference.CASABLANCA,
                ScenarioReference.RABAT, 90, new TarifStandard());

        assertThatThrownBy(() -> service.expedier(expedition))
                .isInstanceOf(AccesRefuseException.class);
        assertThat(expedition.codeEtat())
                .isEqualTo(ma.enset.logistique.etat.CodeEtat.PREPARATION);
    }

    @Test
    void laFacadeConserveLesRefusDetat() {
        Expedition expedition = service.creer("COL-SERVICE", 2);
        service.ajouterTroncon(expedition, ScenarioReference.CASABLANCA,
                ScenarioReference.RABAT, 90, new TarifStandard());

        assertThatThrownBy(() -> service.confirmer(expedition))
                .isInstanceOf(TransitionInterditeException.class);
    }
}
