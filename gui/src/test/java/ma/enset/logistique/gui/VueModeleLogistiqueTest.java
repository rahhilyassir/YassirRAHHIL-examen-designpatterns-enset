package ma.enset.logistique.gui;

import ma.enset.logistique.aspect.JournalAppels;
import ma.enset.logistique.exception.TransitionInterditeException;
import ma.enset.logistique.model.Site;
import ma.enset.logistique.model.Troncon;
import ma.enset.logistique.model.TypeSite;
import ma.enset.logistique.securite.AccesRefuseException;
import ma.enset.logistique.securite.ContexteSecurite;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class VueModeleLogistiqueTest {

    private static final Site CASABLANCA = new Site("CAS", "Casablanca", TypeSite.DEPOT);
    private static final Site RABAT = new Site("RAB", "Rabat", TypeSite.CENTRE_DE_TRI);
    private static final Site KENITRA = new Site("KEN", "Kenitra", TypeSite.POINT_RELAIS);

    private final VueModeleLogistique modele = new VueModeleLogistique();

    @BeforeEach
    void preparer() {
        ContexteSecurite.clear();
        JournalAppels.clear();
    }

    @AfterEach
    void nettoyer() {
        ContexteSecurite.clear();
        JournalAppels.clear();
    }

    private void creerScenarioStandard() {
        modele.creerExpedition("COL-GUI", 2);
        modele.ajouterTroncon(CASABLANCA, RABAT, 90, "STANDARD");
        modele.ajouterTroncon(RABAT, KENITRA, 45, "STANDARD");
    }

    @Test
    void exposeLaCreationEtLeCout() {
        creerScenarioStandard();

        assertThat(modele.troncons()).hasSize(2);
        assertThat(modele.texteCout()).isEqualTo("26.80 DH");
        assertThat(modele.texteEtat()).isEqualTo("Préparation (PREPARATION)");
        assertThat(modele.textePolitique(modele.troncons().get(0))).isEqualTo("Standard");
        assertThat(modele.texteOptions(modele.troncons().get(0))).isEqualTo("aucune");
    }

    @Test
    void exposeLesOptionsEtLeRemplacementDePolitique() {
        creerScenarioStandard();
        Troncon premier = modele.troncons().get(0);

        modele.ajouterOption(premier, "SUIVI");
        modele.ajouterOption(premier, "MANUTENTION");
        assertThat(modele.texteCoutTroncon(premier)).isEqualTo("25.20 DH");
        assertThat(modele.texteCout()).isEqualTo("36.80 DH");
        assertThat(modele.texteOptions(premier)).isEqualTo("Suivi renforce, Manutention speciale");

        modele.remplacerPolitique(premier, "EXPRESS");
        assertThat(modele.textePolitique(premier)).isEqualTo("Express");
        assertThat(modele.texteCout()).isEqualTo("46.40 DH");
        assertThat(modele.texteOptions(premier)).contains("Suivi renforce");
    }

    @Test
    void piloteLeRoleEtLesTransitions() {
        creerScenarioStandard();
        modele.definirRole("CLIENT");

        assertThatThrownBy(modele::expedier)
                .isInstanceOf(AccesRefuseException.class);
        assertThat(modele.texteEtat()).isEqualTo("Préparation (PREPARATION)");

        modele.definirRole("AGENT");
        modele.expedier();
        assertThat(modele.texteEtat()).isEqualTo("En transit (EN_TRANSIT)");
        modele.confirmerLivraison();
        assertThat(modele.texteEtat()).isEqualTo("Livrée (LIVREE)");

        assertThatThrownBy(modele::confirmerLivraison)
                .isInstanceOf(TransitionInterditeException.class);
    }

    @Test
    void gereLesAbonnementsDesPanneauxDObservation() {
        creerScenarioStandard();
        modele.definirRole("AGENT");
        modele.abonnerTableauDeBord(true);
        modele.abonnerServiceClient(true);

        modele.expedier();
        assertThat(modele.texteEvenements()).contains("Préparation -> En transit");
        assertThat(modele.texteMessagesClient()).contains("Votre colis COL-GUI est en transit");

        modele.abonnerServiceClient(false);
        modele.confirmerLivraison();

        assertThat(modele.texteEvenements()).contains("En transit -> Livrée");
        assertThat(modele.messagesServiceClient()).hasSize(1);
    }

    @Test
    void exposeLeJournalDesAppels() {
        modele.creerExpedition("COL-GUI", 2);
        modele.ajouterTroncon(CASABLANCA, RABAT, 90, "STANDARD");

        assertThat(modele.texteJournal()).contains("Expedition.ajouterTroncon -> SUCCES");

        JournalAppels.clear();
        modele.definirRole("CLIENT");
        assertThatThrownBy(modele::expedier).isInstanceOf(AccesRefuseException.class);

        assertThat(modele.texteJournal()).contains("Expedition.expedier -> EXCEPTION(AccesRefuseException");
    }

    @Test
    void formateLesMontantsEtLesSites() {
        Site site = modele.creerSite("CAS", "Casablanca", TypeSite.DEPOT);

        assertThat(site.getCode()).isEqualTo("CAS");
        assertThat(modele.formaterCout(new java.math.BigDecimal("26.8"))).isEqualTo("26.80 DH");
        assertThat(modele.texteEtat()).isEqualTo("Aucune expedition");
        assertThat(modele.troncons()).isEmpty();
    }

    @Test
    void unRoleInconnuEstRejete() {
        assertThatThrownBy(() -> modele.definirRole("ADMIN"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
