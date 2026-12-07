package ma.enset.logistique.observer;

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

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ObserverTest {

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
    void notifieChaqueTransitionReussieAvecLesEtatsPrecedentEtSuivant() {
        Expedition expedition = ScenarioReference.expeditionStandard();
        Enregistreur observateur = new Enregistreur();
        expedition.abonner(observateur);

        expedition.expedier();
        expedition.confirmerLivraison();

        assertThat(observateur.evenements).hasSize(2);
        EvenementExpedition premier = observateur.evenements.get(0);
        assertThat(premier.expedition()).isSameAs(expedition);
        assertThat(premier.ancienEtat()).isEqualTo("Préparation");
        assertThat(premier.nouvelEtat()).isEqualTo("En transit");
        assertThat(premier.horodatage()).isNotNull();

        EvenementExpedition second = observateur.evenements.get(1);
        assertThat(second.ancienEtat()).isEqualTo("En transit");
        assertThat(second.nouvelEtat()).isEqualTo("Livrée");
        assertThat(second.expedition()).isSameAs(expedition);
    }

    @Test
    void lObservateurVoitDEjaLeNouvelEtatPendantLaNotification() {
        Expedition expedition = ScenarioReference.expeditionStandard();
        List<String> etatsVus = new ArrayList<>();
        expedition.abonner(evenement -> etatsVus.add(evenement.expedition().nomEtat()));

        expedition.expedier();
        expedition.confirmerLivraison();

        assertThat(etatsVus).containsExactly("En transit", "Livrée");
    }

    @Test
    void ignoreUnAbonnementEnDouble() {
        Expedition expedition = ScenarioReference.expeditionStandard();
        Enregistreur observateur = new Enregistreur();
        expedition.abonner(observateur);
        expedition.abonner(observateur);

        expedition.expedier();

        assertThat(observateur.evenements).hasSize(1);
        assertThat(expedition.getObservateurs()).containsExactly(observateur);
    }

    @Test
    void unObservateurDesabonneNeRecoitPlusRien() {
        Expedition expedition = ScenarioReference.expeditionStandard();
        Enregistreur observateur = new Enregistreur();
        expedition.abonner(observateur);
        expedition.expedier();

        expedition.desabonner(observateur);
        expedition.confirmerLivraison();

        assertThat(observateur.evenements).hasSize(1);
        assertThat(expedition.getObservateurs()).isEmpty();
    }

    @Test
    void desabonnerUnObservateurInconnuEstSansEffet() {
        Expedition expedition = ScenarioReference.expeditionStandard();

        assertThatCode(() -> expedition.desabonner(new Enregistreur()))
                .doesNotThrowAnyException();
        assertThat(expedition.getObservateurs()).isEmpty();
    }

    @Test
    void unObservateurPeutSeDesabonnerPendantLaNotification() {
        Expedition expedition = ScenarioReference.expeditionStandard();
        Enregistreur autoDesabonne = new Enregistreur() {
            @Override
            public void recevoir(EvenementExpedition evenement) {
                super.recevoir(evenement);
                expedition.desabonner(this);
            }
        };
        expedition.abonner(autoDesabonne);

        assertThatCode(expedition::expedier).doesNotThrowAnyException();
        expedition.confirmerLivraison();

        assertThat(autoDesabonne.evenements).hasSize(1);
        assertThat(expedition.getObservateurs()).isEmpty();
    }

    @Test
    void aucunEvenementSurUnAppelRefuseOuUnItineraireInvalide() {
        Enregistreur observateur = new Enregistreur();

        Expedition expeditionValide = ScenarioReference.expeditionStandard();
        expeditionValide.abonner(observateur);
        assertThatThrownBy(expeditionValide::confirmerLivraison)
                .isInstanceOf(TransitionInterditeException.class);

        Expedition expeditionVide = new Expedition(new Colis("COL-VIDE", 1));
        expeditionVide.abonner(observateur);
        assertThatThrownBy(expeditionVide::expedier)
                .isInstanceOf(ItineraireInvalideException.class);

        Expedition expeditionDiscontinue = new Expedition(new Colis("COL-DISC", 1));
        expeditionDiscontinue.abonner(observateur);
        expeditionDiscontinue.ajouterTroncon(new Troncon(
                ScenarioReference.CASABLANCA, ScenarioReference.RABAT, 90, new TarifStandard()));
        assertThatThrownBy(() -> expeditionDiscontinue.ajouterTroncon(new Troncon(
                ScenarioReference.KENITRA, ScenarioReference.CASABLANCA, 45, new TarifStandard())))
                .isInstanceOf(ItineraireInvalideException.class);

        assertThat(observateur.evenements).isEmpty();
    }

    @Test
    void unObservateurQuiEchoueNeBloqueNiLaTransitionNiLesAutres() {
        Expedition expedition = ScenarioReference.expeditionStandard();
        Enregistreur defaillant = new Enregistreur() {
            @Override
            public void recevoir(EvenementExpedition evenement) {
                super.recevoir(evenement);
                throw new IllegalStateException("panne simulee");
            }
        };
        Enregistreur normal = new Enregistreur();
        expedition.abonner(defaillant);
        expedition.abonner(normal);

        assertThatCode(expedition::expedier).doesNotThrowAnyException();

        assertThat(expedition.codeEtat()).isEqualTo(ma.enset.logistique.etat.CodeEtat.EN_TRANSIT);
        assertThat(defaillant.evenements).hasSize(1);
        assertThat(normal.evenements).hasSize(1);
        assertThat(normal.evenements.get(0).nouvelEtat()).isEqualTo("En transit");
    }

    @Test
    void leTableauDeBordConserveUnHistoriqueInterrogeable() {
        Expedition expedition = ScenarioReference.expeditionStandard();
        TableauDeBord tableau = new TableauDeBord();
        expedition.abonner(tableau);

        expedition.expedier();
        expedition.confirmerLivraison();

        assertThat(tableau.nombreEvenements()).isEqualTo(2);
        assertThat(tableau.evenements()).hasSize(2);
        assertThat(tableau.compteParEtat())
                .containsEntry("En transit", 1L)
                .containsEntry("Livrée", 1L);
        assertThat(tableau.nombrePourEtat("En transit")).isEqualTo(1);
        assertThat(tableau.nombrePourEtat("Préparation")).isZero();
        assertThat(tableau.dernierEvenement()).hasValueSatisfying(
                evenement -> assertThat(evenement.nouvelEtat()).isEqualTo("Livrée"));
    }

    @Test
    void leTableauDeBordVideNaPasDeDernierEvenement() {
        assertThat(new TableauDeBord().dernierEvenement()).isEmpty();
    }

    @Test
    void leServiceInfoClientProduitUnMessageParTransition() {
        Expedition expedition = ScenarioReference.expeditionStandard();
        ServiceInfoClient service = new ServiceInfoClient();
        expedition.abonner(service);

        expedition.expedier();
        expedition.confirmerLivraison();

        assertThat(service.messages()).containsExactly(
                "Votre colis COL-REF est en transit",
                "Votre colis COL-REF a été livré");
    }

    private static class Enregistreur implements ExpeditionObserver {
        protected final List<EvenementExpedition> evenements = new ArrayList<>();

        @Override
        public void recevoir(EvenementExpedition evenement) {
            evenements.add(evenement);
        }
    }
}
