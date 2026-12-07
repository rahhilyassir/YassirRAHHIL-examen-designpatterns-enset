package ma.enset.logistique.gui;

import ma.enset.logistique.aspect.JournalAppels;
import ma.enset.logistique.ext.ExpeditionService;
import ma.enset.logistique.ext.PolitiqueTarifaireFactory;
import ma.enset.logistique.legacy.AncienCalculateurAdapter;
import ma.enset.logistique.model.Expedition;
import ma.enset.logistique.model.Site;
import ma.enset.logistique.model.Troncon;
import ma.enset.logistique.model.TypeSite;
import ma.enset.logistique.observer.EvenementExpedition;
import ma.enset.logistique.observer.ServiceInfoClient;
import ma.enset.logistique.observer.TableauDeBord;
import ma.enset.logistique.securite.ContexteSecurite;
import ma.enset.logistique.securite.Role;
import ma.enset.logistique.securite.Utilisateur;
import ma.enset.logistique.tarif.OptionTarifaire;
import ma.enset.logistique.tarif.PolitiqueTarifaire;
import ma.enset.logistique.tarif.TarifExpress;
import ma.enset.logistique.tarif.TarifStandard;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Logique de presentation de l'interface graphique, independante de JavaFX.
 */
public final class VueModeleLogistique {

    private final ExpeditionService service = new ExpeditionService();
    private Expedition expedition;
    private TableauDeBord tableauDeBord = new TableauDeBord();
    private ServiceInfoClient serviceInfoClient = new ServiceInfoClient();
    private boolean tableauAbonne;
    private boolean clientAbonne;

    public void creerExpedition(String reference, double poidsKg) {
        expedition = service.creer(reference, poidsKg);
        tableauDeBord = new TableauDeBord();
        serviceInfoClient = new ServiceInfoClient();
        tableauAbonne = false;
        clientAbonne = false;
    }

    public Site creerSite(String code, String nom, TypeSite type) {
        return service.creerSite(code, nom, type);
    }

    public void ajouterTroncon(Site depart, Site arrivee, double distanceKm, String codePolitique) {
        PolitiqueTarifaire politique = PolitiqueTarifaireFactory.creerPolitique(codePolitique);
        service.ajouterTroncon(expeditionRequise(), depart, arrivee, distanceKm, politique);
    }

    public void ajouterOption(Troncon troncon, String codeOption) {
        OptionTarifaire option = PolitiqueTarifaireFactory.creerOption(codeOption);
        service.ajouterOption(troncon, option);
    }

    public void remplacerPolitique(Troncon troncon, String codePolitique) {
        service.remplacerPolitique(troncon, PolitiqueTarifaireFactory.creerPolitique(codePolitique));
    }

    public void retirerDernierTroncon() {
        service.retirerDernierTroncon(expeditionRequise());
    }

    public void expedier() {
        service.expedier(expeditionRequise());
    }

    public void confirmerLivraison() {
        service.confirmer(expeditionRequise());
    }

    public void definirRole(String role) {
        if (role == null || role.isBlank() || role.equals("Aucun")) {
            ContexteSecurite.clear();
            return;
        }
        Role roleApplique = switch (role) {
            case "AGENT" -> Role.AGENT;
            case "CLIENT" -> Role.CLIENT;
            default -> throw new IllegalArgumentException("Role inconnu : " + role);
        };
        ContexteSecurite.connecter(new Utilisateur(role.toLowerCase(Locale.ROOT) + "-gui", roleApplique));
    }

    public void abonnerTableauDeBord(boolean abonne) {
        Expedition expeditionCourante = expeditionRequise();
        if (abonne == tableauAbonne) {
            return;
        }
        if (abonne) {
            service.abonner(expeditionCourante, tableauDeBord);
        } else {
            service.desabonner(expeditionCourante, tableauDeBord);
        }
        tableauAbonne = abonne;
    }

    public void abonnerServiceClient(boolean abonne) {
        Expedition expeditionCourante = expeditionRequise();
        if (abonne == clientAbonne) {
            return;
        }
        if (abonne) {
            service.abonner(expeditionCourante, serviceInfoClient);
        } else {
            service.desabonner(expeditionCourante, serviceInfoClient);
        }
        clientAbonne = abonne;
    }

    public Expedition expedition() {
        return expedition;
    }

    public List<Troncon> troncons() {
        return expedition == null ? List.of() : service.troncons(expedition);
    }

    public BigDecimal estimer() {
        return service.estimer(expeditionRequise());
    }

    public String texteEtat() {
        return expedition == null
                ? "Aucune expedition"
                : service.etat(expedition) + " (" + service.codeEtat(expedition) + ")";
    }

    public String texteCout() {
        if (expedition == null || !expedition.itineraireValide()) {
            return "0.00 DH";
        }
        return formaterCout(service.estimer(expedition));
    }

    public String texteCoutTroncon(Troncon troncon) {
        if (expedition == null || troncon == null) {
            return "";
        }
        return formaterCout(service.coutTroncon(troncon, service.poids(expedition)));
    }

    public String textePolitique(Troncon troncon) {
        if (troncon == null) {
            return "";
        }
        PolitiqueTarifaire politique = troncon.getPolitiqueBase();
        if (politique instanceof TarifStandard) {
            return "Standard";
        }
        if (politique instanceof TarifExpress) {
            return "Express";
        }
        if (politique instanceof AncienCalculateurAdapter) {
            return "Legacy";
        }
        return politique.getClass().getSimpleName();
    }

    public String texteOptions(Troncon troncon) {
        if (troncon == null || troncon.getOptions().isEmpty()) {
            return "aucune";
        }
        return troncon.getOptions().stream()
                .map(OptionTarifaire::libelle)
                .collect(Collectors.joining(", "));
    }

    public List<EvenementExpedition> evenementsTableauDeBord() {
        return tableauDeBord.evenements();
    }

    public List<String> messagesServiceClient() {
        return serviceInfoClient.messages();
    }

    public List<JournalAppels.Entree> journal() {
        return JournalAppels.entries();
    }

    public String texteJournal() {
        return JournalAppels.entries().stream()
                .map(entree -> entree.estSucces()
                        ? entree.methode() + " -> SUCCES"
                        : entree.methode() + " -> EXCEPTION(" + entree.typeException()
                                + ": " + entree.messageException() + ")")
                .collect(Collectors.joining(System.lineSeparator()));
    }

    public String texteEvenements() {
        return tableauDeBord.evenements().stream()
                .map(evenement -> evenement.ancienEtat() + " -> " + evenement.nouvelEtat())
                .collect(Collectors.joining(System.lineSeparator()));
    }

    public String texteMessagesClient() {
        return String.join(System.lineSeparator(), serviceInfoClient.messages());
    }

    public String formaterCout(BigDecimal cout) {
        return cout.setScale(2, RoundingMode.HALF_UP).toPlainString() + " DH";
    }

    private Expedition expeditionRequise() {
        if (expedition == null) {
            throw new IllegalStateException("Créez d'abord une expédition");
        }
        return expedition;
    }
}
