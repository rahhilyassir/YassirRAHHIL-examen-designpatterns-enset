package ma.enset.logistique.etat;

import ma.enset.logistique.ScenarioReference;
import ma.enset.logistique.aspect.JournalAppels;
import ma.enset.logistique.exception.ItineraireInvalideException;
import ma.enset.logistique.exception.TransitionInterditeException;
import ma.enset.logistique.model.Colis;
import ma.enset.logistique.model.Expedition;
import ma.enset.logistique.model.Troncon;
import ma.enset.logistique.securite.ContexteSecurite;
import ma.enset.logistique.securite.Role;
import ma.enset.logistique.securite.Utilisateur;
import ma.enset.logistique.tarif.TarifStandard;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThatCode;

class EtatExpeditionTest {

    @BeforeEach
    void connecterUnAgent() {
        ContexteSecurite.connecter(new Utilisateur("agent-test", Role.AGENT));
    }

    @AfterEach
    void nettoyerLeContexte() {
        ContexteSecurite.clear();
        JournalAppels.clear();
    }

    @Test
    void demarreEnPreparation() {
        Expedition expedition = new Expedition(new Colis("COL-1", 2));

        assertThat(expedition.codeEtat()).isEqualTo(CodeEtat.PREPARATION);
        assertThat(expedition.nomEtat()).isEqualTo("Préparation");
    }

    @Test
    void nommeLesEtatsEnFrancais() {
        Expedition expedition = ScenarioReference.expeditionStandard();
        assertThat(expedition.nomEtat()).isEqualTo("Préparation");

        expedition.expedier();
        assertThat(expedition.codeEtat()).isEqualTo(CodeEtat.EN_TRANSIT);
        assertThat(expedition.nomEtat()).isEqualTo("En transit");

        expedition.confirmerLivraison();
        assertThat(expedition.codeEtat()).isEqualTo(CodeEtat.LIVREE);
        assertThat(expedition.nomEtat()).isEqualTo("Livrée");
    }

    @Test
    void preparationAutoriseLesModificationsEtLExpedition() {
        Expedition expedition = ScenarioReference.expeditionStandard();

        assertThatCode(() -> expedition.retirerDernierTroncon()).doesNotThrowAnyException();
        assertThatCode(expedition::expedier).doesNotThrowAnyException();

        assertThat(expedition.codeEtat()).isEqualTo(CodeEtat.EN_TRANSIT);
    }

    @Test
    void preparationRefuseLaConfirmationDeLivraison() {
        Expedition expedition = ScenarioReference.expeditionStandard();

        assertThatThrownBy(expedition::confirmerLivraison)
                .isInstanceOf(TransitionInterditeException.class);
        assertThat(expedition.codeEtat()).isEqualTo(CodeEtat.PREPARATION);
        assertThat(expedition.getTroncons()).hasSize(2);
    }

    @Test
    void expedierUnItineraireVideEchoueEtConserveLEtat() {
        Expedition expedition = new Expedition(new Colis("COL-1", 2));

        assertThatThrownBy(expedition::expedier)
                .isInstanceOf(ItineraireInvalideException.class);
        assertThat(expedition.codeEtat()).isEqualTo(CodeEtat.PREPARATION);
        assertThat(expedition.getTroncons()).isEmpty();
    }

    @Test
    void enTransitRefuseUneNouvelleExpeditionEtLesModifications() {
        Expedition expedition = enTransit();

        assertThatThrownBy(expedition::expedier)
                .isInstanceOf(TransitionInterditeException.class);
        assertThatThrownBy(() -> expedition.ajouterTroncon(tronconSurPlace()))
                .isInstanceOf(TransitionInterditeException.class);
        assertThatThrownBy(expedition::retirerDernierTroncon)
                .isInstanceOf(TransitionInterditeException.class);
        assertThat(expedition.codeEtat()).isEqualTo(CodeEtat.EN_TRANSIT);
        assertThat(expedition.getTroncons()).hasSize(2);
    }

    @Test
    void enTransitAutoriseLaConfirmationDeLivraison() {
        Expedition expedition = enTransit();

        expedition.confirmerLivraison();

        assertThat(expedition.codeEtat()).isEqualTo(CodeEtat.LIVREE);
    }

    @Test
    void livreeRefuseToutesLesOperations() {
        Expedition expedition = livree();

        assertThatThrownBy(expedition::expedier)
                .isInstanceOf(TransitionInterditeException.class);
        assertThatThrownBy(expedition::confirmerLivraison)
                .isInstanceOf(TransitionInterditeException.class);
        assertThatThrownBy(() -> expedition.ajouterTroncon(tronconSurPlace()))
                .isInstanceOf(TransitionInterditeException.class);
        assertThatThrownBy(expedition::retirerDernierTroncon)
                .isInstanceOf(TransitionInterditeException.class);
        assertThat(expedition.codeEtat()).isEqualTo(CodeEtat.LIVREE);
        assertThat(expedition.getTroncons()).hasSize(2);
    }

    @Test
    void laMatriceDesTransitionsEstComplete() {
        record Cas(CodeEtat etatInitial, String operation, boolean autorise) {
        }
        List<Cas> cas = List.of(
                new Cas(CodeEtat.PREPARATION, "ajouter", true),
                new Cas(CodeEtat.PREPARATION, "retirer", true),
                new Cas(CodeEtat.PREPARATION, "expedier", true),
                new Cas(CodeEtat.PREPARATION, "confirmer", false),
                new Cas(CodeEtat.EN_TRANSIT, "ajouter", false),
                new Cas(CodeEtat.EN_TRANSIT, "retirer", false),
                new Cas(CodeEtat.EN_TRANSIT, "expedier", false),
                new Cas(CodeEtat.EN_TRANSIT, "confirmer", true),
                new Cas(CodeEtat.LIVREE, "ajouter", false),
                new Cas(CodeEtat.LIVREE, "retirer", false),
                new Cas(CodeEtat.LIVREE, "expedier", false),
                new Cas(CodeEtat.LIVREE, "confirmer", false)
        );

        for (Cas c : cas) {
            Expedition expedition = expeditionDans(c.etatInitial());
            int tronconsAvant = expedition.getTroncons().size();
            CodeEtat etatAvant = expedition.codeEtat();

            if (c.autorise()) {
                assertThatCode(() -> executer(expedition, c.operation()))
                        .as("operation %s en %s", c.operation(), c.etatInitial())
                        .doesNotThrowAnyException();
            } else {
                assertThatThrownBy(() -> executer(expedition, c.operation()))
                        .as("operation %s en %s", c.operation(), c.etatInitial())
                        .isInstanceOf(TransitionInterditeException.class);
                assertThat(expedition.codeEtat()).isEqualTo(etatAvant);
                assertThat(expedition.getTroncons()).hasSize(tronconsAvant);
            }
        }
    }

    @Test
    void leCoutResteDisponibleDansTousLesEtats() {
        Expedition expedition = ScenarioReference.expeditionStandard();
        assertThat(expedition.estimerCout()).isEqualByComparingTo("26.80");

        expedition.expedier();
        assertThat(expedition.estimerCout()).isEqualByComparingTo("26.80");

        expedition.confirmerLivraison();
        assertThat(expedition.estimerCout()).isEqualByComparingTo("26.80");
    }

    private void executer(Expedition expedition, String operation) {
        switch (operation) {
            case "ajouter" -> expedition.ajouterTroncon(tronconSurPlace());
            case "retirer" -> expedition.retirerDernierTroncon();
            case "expedier" -> expedition.expedier();
            case "confirmer" -> expedition.confirmerLivraison();
            default -> throw new IllegalArgumentException("Operation inconnue : " + operation);
        }
    }

    private Expedition expeditionDans(CodeEtat etat) {
        return switch (etat) {
            case PREPARATION -> ScenarioReference.expeditionStandard();
            case EN_TRANSIT -> enTransit();
            case LIVREE -> livree();
        };
    }

    private Expedition enTransit() {
        Expedition expedition = ScenarioReference.expeditionStandard();
        expedition.expedier();
        return expedition;
    }

    private Expedition livree() {
        Expedition expedition = enTransit();
        expedition.confirmerLivraison();
        return expedition;
    }

    private Troncon tronconSurPlace() {
        return new Troncon(ScenarioReference.KENITRA, ScenarioReference.KENITRA, 10, new TarifStandard());
    }
}
