package ma.enset.logistique.demo;

import ma.enset.logistique.aspect.JournalAppels;
import ma.enset.logistique.etat.CodeEtat;
import ma.enset.logistique.exception.ItineraireInvalideException;
import ma.enset.logistique.exception.TransitionInterditeException;
import ma.enset.logistique.legacy.AncienCalculateur;
import ma.enset.logistique.legacy.AncienCalculateurAdapter;
import ma.enset.logistique.model.Colis;
import ma.enset.logistique.model.Expedition;
import ma.enset.logistique.model.Site;
import ma.enset.logistique.model.Troncon;
import ma.enset.logistique.model.TypeSite;
import ma.enset.logistique.observer.ServiceInfoClient;
import ma.enset.logistique.observer.TableauDeBord;
import ma.enset.logistique.securite.AccesRefuseException;
import ma.enset.logistique.securite.ContexteSecurite;
import ma.enset.logistique.securite.Role;
import ma.enset.logistique.securite.Utilisateur;
import ma.enset.logistique.tarif.OptionManutentionSpeciale;
import ma.enset.logistique.tarif.OptionSuiviRenforce;
import ma.enset.logistique.tarif.PolitiqueTarifaire;
import ma.enset.logistique.tarif.TarifExpress;
import ma.enset.logistique.tarif.TarifStandard;

import java.math.BigDecimal;

/**
 * Demonstration console deterministe du systeme logistique.
 */
public final class DemoConsole {

    private static final String SEPARATEUR = "=".repeat(78);

    private DemoConsole() {
    }

    public static void main(String[] args) {
        ContexteSecurite.clear();
        JournalAppels.clear();

        Site casablanca = new Site("CAS", "Casablanca", TypeSite.DEPOT);
        Site rabat = new Site("RAB", "Rabat", TypeSite.CENTRE_DE_TRI);
        Site kenitra = new Site("KEN", "Kenitra", TypeSite.POINT_RELAIS);

        section1Modele(casablanca, rabat, kenitra);
        section2Tarifs(casablanca, rabat, kenitra);
        section3Adaptateur(casablanca, rabat, kenitra);
        section4Options(casablanca, rabat, kenitra);
        section5RemplacementPolitique(casablanca, rabat, kenitra);
        section6Etats(casablanca, rabat, kenitra);
        section7Observers(casablanca, rabat, kenitra);
        section8Journalisation(casablanca, rabat, kenitra);
        section9ControleAcces(casablanca, rabat, kenitra);

        ContexteSecurite.clear();
        titre("DEMO TERMINEE");
        System.out.println("Toutes les sections ont ete executees sans erreur.");
    }

    private static void section1Modele(Site casablanca, Site rabat, Site kenitra) {
        titre("1. MODELE ET ITINERAIRE");
        Colis colis = new Colis("COL-2026-001", 2);
        Expedition expedition = new Expedition(colis);
        expedition.ajouterTroncon(new Troncon(casablanca, rabat, 90, new TarifStandard()));
        expedition.ajouterTroncon(new Troncon(rabat, kenitra, 45, new TarifStandard()));

        System.out.println("Colis : " + colis.getReference() + " (" + colis.getPoidsKg() + " kg)");
        for (Troncon troncon : expedition.getTroncons()) {
            System.out.println("Tronçon : " + troncon.getDepart().getCode()
                    + " -> " + troncon.getArrivee().getCode()
                    + " (" + troncon.getDistanceKm() + " km)");
        }
        System.out.println("Itinéraire valide : " + expedition.itineraireValide());
        System.out.println("État initial : " + expedition.nomEtat());
    }

    private static void section2Tarifs(Site casablanca, Site rabat, Site kenitra) {
        titre("2. TARIF STANDARD ET EXPRESS (STRATEGY)");
        Expedition standard = expeditionStandard(casablanca, rabat, kenitra);
        Expedition express = expeditionExpress(casablanca, rabat, kenitra);

        System.out.println("Standard :");
        afficherDetail(standard);
        System.out.println("Express :");
        afficherDetail(express);
    }

    private static void section3Adaptateur(Site casablanca, Site rabat, Site kenitra) {
        titre("3. ADAPTATEUR DE L'ANCIEN CALCULATEUR");
        AncienCalculateurAdapter adaptateur = new AncienCalculateurAdapter();
        Expedition expedition = new Expedition(new Colis("COL-ADAPTER", 2));
        expedition.ajouterTroncon(new Troncon(casablanca, rabat, 90, adaptateur));
        expedition.ajouterTroncon(new Troncon(rabat, kenitra, 45, adaptateur));

        System.out.println("Ancien calculateur : " + new AncienCalculateur().prixCentimes(2000, 90)
                + " centimes pour 90 km et 2 kg");
        afficherDetail(expedition);
        System.out.println("Équivalent au tarif standard : "
                + (expedition.estimerCout().compareTo(new BigDecimal("26.80")) == 0));
    }

    private static void section4Options(Site casablanca, Site rabat, Site kenitra) {
        titre("4. OPTIONS CUMULATIVES (DECORATOR)");
        Expedition expedition = expeditionStandard(casablanca, rabat, kenitra);
        Troncon premier = expedition.getTroncons().get(0);
        premier.ajouterOption(new OptionSuiviRenforce());
        premier.ajouterOption(new OptionManutentionSpeciale());

        System.out.println("Options du premier tronçon :");
        for (var option : premier.getOptions()) {
            System.out.println("  - " + option.libelle() + " : +" + option.montant() + " DH");
        }
        afficherDetail(expedition);
    }

    private static void section5RemplacementPolitique(Site casablanca, Site rabat, Site kenitra) {
        titre("5. REMPLACEMENT DE POLITIQUE EN CONSERVANT LES OPTIONS");
        Expedition expedition = expeditionStandard(casablanca, rabat, kenitra);
        Troncon premier = expedition.getTroncons().get(0);
        premier.ajouterOption(new OptionSuiviRenforce());
        premier.ajouterOption(new OptionManutentionSpeciale());
        System.out.println("Avant : " + premier.getPolitiqueBase().getClass().getSimpleName()
                + " / options = " + premier.getOptions().size());

        premier.remplacerPolitique(new TarifExpress());

        System.out.println("Après : " + premier.getPolitiqueBase().getClass().getSimpleName()
                + " / options = " + premier.getOptions().size());
        afficherDetail(expedition);
    }

    private static void section6Etats(Site casablanca, Site rabat, Site kenitra) {
        titre("6. ETATS : PREPARATION, EN TRANSIT, LIVREE (STATE)");
        ContexteSecurite.connecter(new Utilisateur("agent-demo", Role.AGENT));
        Expedition expedition = expeditionStandard(casablanca, rabat, kenitra);
        System.out.println("État courant : " + expedition.nomEtat() + " (" + expedition.codeEtat() + ")");

        refuser("confirmer la livraison en Préparation", expedition::confirmerLivraison);
        expedition.expedier();
        System.out.println("Après expédition : " + expedition.nomEtat() + " (" + expedition.codeEtat() + ")");

        refuser("ajouter un tronçon en transit", () -> expedition.ajouterTroncon(
                new Troncon(kenitra, kenitra, 5, new TarifStandard())));
        expedition.confirmerLivraison();
        System.out.println("Après confirmation : " + expedition.nomEtat() + " (" + expedition.codeEtat() + ")");
        refuser("confirmer une livraison déjà livrée", expedition::confirmerLivraison);
    }

    private static void section7Observers(Site casablanca, Site rabat, Site kenitra) {
        titre("7. OBSERVERS : TABLEAU DE BORD ET SERVICE CLIENT");
        ContexteSecurite.connecter(new Utilisateur("agent-demo", Role.AGENT));
        Expedition expedition = expeditionStandard(casablanca, rabat, kenitra);
        TableauDeBord tableau = new TableauDeBord();
        ServiceInfoClient service = new ServiceInfoClient();
        expedition.abonner(tableau);
        expedition.abonner(service);
        expedition.abonner(tableau);

        System.out.println("Observateurs abonnés : " + expedition.getObservateurs().size()
                + " (doublon ignoré)");
        expedition.expedier();
        expedition.desabonner(service);
        expedition.confirmerLivraison();

        System.out.println("Événements du tableau de bord :");
        tableau.evenements().forEach(evenement ->
                System.out.println("  - " + evenement.ancienEtat() + " -> " + evenement.nouvelEtat()));
        System.out.println("Messages reçus par le client après désabonnement :");
        service.messages().forEach(message -> System.out.println("  - " + message));
        System.out.println("Total d'événements pour En transit : "
                + tableau.nombrePourEtat("En transit"));
    }

    private static void section8Journalisation(Site casablanca, Site rabat, Site kenitra) {
        titre("8. JOURNALISATION DES APPELS (ASPECT)");
        JournalAppels.clear();
        new TarifStandard().calculer(2, 90);

        Expedition expedition = new Expedition(new Colis("COL-JOURNAL", 2));
        expedition.ajouterTroncon(new Troncon(casablanca, rabat, 90, new TarifStandard()));
        try {
            expedition.ajouterTroncon(new Troncon(kenitra, casablanca, 45, new TarifStandard()));
            System.out.println("ERREUR : la rupture de continuité aurait dû être refusée");
        } catch (ItineraireInvalideException exception) {
            System.out.println("Rupture de continuité refusée : " + exception.getMessage());
        }

        System.out.println("Entrées du journal :");
        for (JournalAppels.Entree entree : JournalAppels.entries()) {
            String suffixe = entree.estSucces()
                    ? "SUCCES"
                    : "EXCEPTION(" + entree.typeException() + ": " + entree.messageException() + ")";
            System.out.println("  - " + entree.methode() + " -> " + suffixe);
        }
    }

    private static void section9ControleAcces(Site casablanca, Site rabat, Site kenitra) {
        titre("9. CONTROLE D'ACCES (ASPECT)");
        JournalAppels.clear();
        ContexteSecurite.clear();
        Expedition expedition = expeditionStandard(casablanca, rabat, kenitra);
        TableauDeBord tableau = new TableauDeBord();
        expedition.abonner(tableau);

        refuser("expédier sans utilisateur", expedition::expedier);
        System.out.println("État après refus sans utilisateur : " + expedition.nomEtat());
        System.out.println("Événements notifiés après refus : " + tableau.nombreEvenements());

        ContexteSecurite.connecter(new Utilisateur("client-demo", Role.CLIENT));
        refuser("expédier avec le rôle CLIENT", expedition::expedier);
        System.out.println("État après refus CLIENT : " + expedition.nomEtat());

        ContexteSecurite.connecter(new Utilisateur("agent-demo", Role.AGENT));
        expedition.expedier();
        System.out.println("État après expédition par AGENT : " + expedition.nomEtat());
        System.out.println("Événements notifiés : " + tableau.nombreEvenements());

        long refusJournalises = JournalAppels.entries().stream()
                .filter(entree -> entree.methode().equals("Expedition.expedier"))
                .filter(entree -> entree.resultat() == JournalAppels.Resultat.EXCEPTION)
                .filter(entree -> "AccesRefuseException".equals(entree.typeException()))
                .count();
        System.out.println("Refus d'accès journalisés : " + refusJournalises);
    }

    private static Expedition expeditionStandard(Site casablanca, Site rabat, Site kenitra) {
        PolitiqueTarifaire standard = new TarifStandard();
        Expedition expedition = new Expedition(new Colis("COL-REF", 2));
        expedition.ajouterTroncon(new Troncon(casablanca, rabat, 90, standard));
        expedition.ajouterTroncon(new Troncon(rabat, kenitra, 45, standard));
        return expedition;
    }

    private static Expedition expeditionExpress(Site casablanca, Site rabat, Site kenitra) {
        PolitiqueTarifaire express = new TarifExpress();
        Expedition expedition = new Expedition(new Colis("COL-EXPRESS", 2));
        expedition.ajouterTroncon(new Troncon(casablanca, rabat, 90, express));
        expedition.ajouterTroncon(new Troncon(rabat, kenitra, 45, express));
        return expedition;
    }

    private static void afficherDetail(Expedition expedition) {
        for (int i = 0; i < expedition.getTroncons().size(); i++) {
            System.out.println("  Tronçon " + (i + 1) + " : "
                    + expedition.getTroncons().get(i).cout(expedition.getColis().getPoidsKg()) + " DH");
        }
        System.out.println("  Total : " + expedition.estimerCout() + " DH");
    }

    private static void refuser(String action, Runnable appel) {
        try {
            appel.run();
            System.out.println("[REFUSE] " + action + " : aucune exception (inattendu)");
        } catch (TransitionInterditeException | ItineraireInvalideException
                 | AccesRefuseException exception) {
            System.out.println("[REFUSE] " + action + " -> "
                    + exception.getClass().getSimpleName() + " : " + exception.getMessage());
        }
    }

    private static void titre(String texte) {
        System.out.println();
        System.out.println(SEPARATEUR);
        System.out.println(texte);
        System.out.println(SEPARATEUR);
    }
}
