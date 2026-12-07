package ma.enset.logistique.aspect;

import ma.enset.logistique.ScenarioReference;
import ma.enset.logistique.exception.ItineraireInvalideException;
import ma.enset.logistique.legacy.AncienCalculateurAdapter;
import ma.enset.logistique.model.Colis;
import ma.enset.logistique.model.Expedition;
import ma.enset.logistique.model.Site;
import ma.enset.logistique.model.Troncon;
import ma.enset.logistique.model.TypeSite;
import ma.enset.logistique.observer.EvenementExpedition;
import ma.enset.logistique.observer.ExpeditionObserver;
import ma.enset.logistique.securite.AccesRefuseException;
import ma.enset.logistique.securite.ContexteSecurite;
import ma.enset.logistique.securite.Role;
import ma.enset.logistique.securite.Utilisateur;
import ma.enset.logistique.tarif.OptionSuiviRenforce;
import ma.enset.logistique.tarif.PolitiqueTarifaire;
import ma.enset.logistique.tarif.TarifStandard;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AspectTest {

    @BeforeEach
    void preparerLeContexte() {
        ContexteSecurite.clear();
        JournalAppels.clear();
    }

    @AfterEach
    void nettoyerLeContexte() {
        ContexteSecurite.clear();
        JournalAppels.clear();
    }

    @Test
    void journaliseUnAppelReussi() {
        new TarifStandard().calculer(2, 90);

        assertThat(JournalAppels.entries())
                .anySatisfy(entree -> {
                    assertThat(entree.methode()).isEqualTo("TarifStandard.calculer");
                    assertThat(entree.resultat()).isEqualTo(JournalAppels.Resultat.SUCCES);
                    assertThat(entree.typeException()).isNull();
                });
    }

    @Test
    void journaliseUneExceptionAvecSonTypeEtSonMessage() {
        Expedition expedition = new Expedition(new Colis("COL-1", 2));
        Troncon discontinu = new Troncon(
                ScenarioReference.KENITRA, ScenarioReference.CASABLANCA, 45, new TarifStandard());
        expedition.ajouterTroncon(new Troncon(
                ScenarioReference.CASABLANCA, ScenarioReference.RABAT, 90, new TarifStandard()));

        assertThatThrownBy(() -> expedition.ajouterTroncon(discontinu))
                .isInstanceOf(ItineraireInvalideException.class);

        assertThat(JournalAppels.entries())
                .filteredOn(entree -> entree.methode().equals("Expedition.ajouterTroncon")
                        && entree.resultat() == JournalAppels.Resultat.EXCEPTION)
                .singleElement()
                .satisfies(entree -> {
                    assertThat(entree.typeException()).isEqualTo("ItineraireInvalideException");
                    assertThat(entree.messageException()).isNotBlank();
                });
    }

    @Test
    void propageLExceptionSansLaModifier() {
        RuntimeException sentinelle = new IllegalStateException("panne du calcul");
        PolitiqueTarifaire defaillante = (poids, distance) -> {
            throw sentinelle;
        };
        Troncon troncon = new Troncon(
                ScenarioReference.CASABLANCA, ScenarioReference.RABAT, 90, defaillante);

        assertThatThrownBy(() -> troncon.cout(2)).isSameAs(sentinelle);

        assertThat(JournalAppels.entries())
                .filteredOn(entree -> entree.methode().equals("Troncon.cout"))
                .singleElement()
                .satisfies(entree -> {
                    assertThat(entree.resultat()).isEqualTo(JournalAppels.Resultat.EXCEPTION);
                    assertThat(entree.typeException()).isEqualTo("IllegalStateException");
                });
    }

    @Test
    void couvreLesPaquetsModelTarifEtatEtLegacy() {
        ContexteSecurite.connecter(new Utilisateur("agent-test", Role.AGENT));
        new TarifStandard().calculer(2, 90);
        new AncienCalculateurAdapter().calculer(2, 90);

        Expedition expedition = new Expedition(new Colis("COL-1", 2));
        expedition.ajouterTroncon(new Troncon(
                ScenarioReference.CASABLANCA, ScenarioReference.RABAT, 90, new TarifStandard()));
        expedition.expedier();

        List<String> methodes = JournalAppels.entries().stream()
                .map(JournalAppels.Entree::methode)
                .toList();
        assertThat(methodes)
                .contains("TarifStandard.calculer",
                        "AncienCalculateurAdapter.calculer",
                        "AncienCalculateur.prixCentimes",
                        "Expedition.ajouterTroncon",
                        "Expedition.expedier",
                        "Preparation.expedier");
    }

    @Test
    void neJournaliseNiLesAspectsNiToStringHashCodeEquals() {
        Site site = new Site("CAS", "Casablanca", TypeSite.DEPOT);
        site.toString();
        site.hashCode();
        site.equals(new Site("CAS", "Casablanca", TypeSite.DEPOT));

        List<String> methodes = JournalAppels.entries().stream()
                .map(JournalAppels.Entree::methode)
                .toList();
        assertThat(methodes)
                .noneMatch(methode -> methode.endsWith(".toString"))
                .noneMatch(methode -> methode.endsWith(".hashCode"))
                .noneMatch(methode -> methode.endsWith(".equals"))
                .noneMatch(methode -> methode.startsWith("JournalisationAspect."))
                .noneMatch(methode -> methode.startsWith("ControleAccesAspect."))
                .noneMatch(methode -> methode.startsWith("JournalAppels."));
    }

    @Test
    void refuseSansUtilisateurEtJournaliseCommeException() {
        Expedition expedition = ScenarioReference.expeditionStandard();
        Enregistreur observateur = new Enregistreur();
        expedition.abonner(observateur);

        assertThatThrownBy(expedition::expedier)
                .isInstanceOf(AccesRefuseException.class);

        assertThat(expedition.codeEtat()).isEqualTo(ma.enset.logistique.etat.CodeEtat.PREPARATION);
        assertThat(observateur.evenements).isEmpty();
        assertThat(JournalAppels.entries())
                .filteredOn(entree -> entree.methode().equals("Expedition.expedier"))
                .singleElement()
                .satisfies(entree -> {
                    assertThat(entree.resultat()).isEqualTo(JournalAppels.Resultat.EXCEPTION);
                    assertThat(entree.typeException()).isEqualTo("AccesRefuseException");
                });
    }

    @Test
    void refuseLesOperationsSensiblesPourUnClient() {
        ContexteSecurite.connecter(new Utilisateur("client-test", Role.CLIENT));
        Expedition expedition = ScenarioReference.expeditionStandard();
        Enregistreur observateur = new Enregistreur();
        expedition.abonner(observateur);

        assertThatThrownBy(expedition::expedier)
                .isInstanceOf(AccesRefuseException.class);
        assertThat(expedition.codeEtat()).isEqualTo(ma.enset.logistique.etat.CodeEtat.PREPARATION);
        assertThat(observateur.evenements).isEmpty();

        ContexteSecurite.connecter(new Utilisateur("agent-test", Role.AGENT));
        expedition.expedier();
        ContexteSecurite.connecter(new Utilisateur("client-test", Role.CLIENT));

        assertThatThrownBy(expedition::confirmerLivraison)
                .isInstanceOf(AccesRefuseException.class);
        assertThat(expedition.codeEtat()).isEqualTo(ma.enset.logistique.etat.CodeEtat.EN_TRANSIT);
        assertThat(observateur.evenements).hasSize(1);
    }

    @Test
    void autoriseLesOperationsSensiblesPourUnAgent() {
        ContexteSecurite.connecter(new Utilisateur("agent-test", Role.AGENT));
        Expedition expedition = ScenarioReference.expeditionStandard();

        assertThatCode(expedition::expedier).doesNotThrowAnyException();
        assertThatCode(expedition::confirmerLivraison).doesNotThrowAnyException();

        assertThat(expedition.codeEtat()).isEqualTo(ma.enset.logistique.etat.CodeEtat.LIVREE);
    }

    @Test
    void lesOperationsNonSensiblesFonctionnentSansRole() {
        Expedition expedition = new Expedition(new Colis("COL-1", 2));
        Troncon troncon = new Troncon(
                ScenarioReference.CASABLANCA, ScenarioReference.RABAT, 90, new TarifStandard());

        assertThatCode(() -> {
            expedition.ajouterTroncon(troncon);
            troncon.ajouterOption(new OptionSuiviRenforce());
            troncon.remplacerPolitique(new TarifStandard());
            expedition.estimerCout();
            expedition.retirerDernierTroncon();
        }).doesNotThrowAnyException();
    }

    @Test
    void leTissageEstActifMemeSansUtilisateur() {
        Expedition expedition = ScenarioReference.expeditionStandard();

        assertThatThrownBy(expedition::expedier)
                .isInstanceOf(AccesRefuseException.class);

        assertThat(JournalAppels.entries())
                .anyMatch(entree -> entree.methode().equals("Expedition.expedier")
                        && entree.resultat() == JournalAppels.Resultat.EXCEPTION
                        && "AccesRefuseException".equals(entree.typeException()));
    }

    private static final class Enregistreur implements ExpeditionObserver {
        private final List<EvenementExpedition> evenements = new ArrayList<>();

        @Override
        public void recevoir(EvenementExpedition evenement) {
            evenements.add(evenement);
        }
    }
}
