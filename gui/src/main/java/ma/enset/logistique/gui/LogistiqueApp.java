package ma.enset.logistique.gui;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import ma.enset.logistique.model.Site;
import ma.enset.logistique.model.Troncon;
import ma.enset.logistique.model.TypeSite;

import java.util.Arrays;

/**
 * Application JavaFX de preparation et de suivi des expeditions.
 */
public final class LogistiqueApp extends Application {

    private static final String AUCUN_ROLE = "Aucun";

    private final VueModeleLogistique modele = new VueModeleLogistique();
    private final ObservableList<Site> sites = FXCollections.observableArrayList();
    private final ObservableList<Troncon> troncons = FXCollections.observableArrayList();

    private static boolean smokeReussi = true;

    private final TextField champReference = new TextField("COL-2026-001");
    private final TextField champPoids = new TextField("2");
    private final TextField champCodeSite = new TextField();
    private final TextField champNomSite = new TextField();
    private final TextField champDistance = new TextField("90");
    private final ComboBox<TypeSite> comboTypeSite = new ComboBox<>();
    private final ComboBox<Site> comboDepart = new ComboBox<>();
    private final ComboBox<Site> comboArrivee = new ComboBox<>();
    private final ComboBox<String> comboPolitique = new ComboBox<>();
    private final ComboBox<String> comboNouvellePolitique = new ComboBox<>();
    private final ChoiceBox<String> choixRole = new ChoiceBox<>();
    private final TableView<Troncon> tableTroncons = new TableView<>();
    private final Label labelEtat = new Label();
    private final Label labelTotal = new Label("0.00 DH");
    private final Label labelMessage = new Label();
    private final TextArea zoneEvenements = new TextArea();
    private final TextArea zoneMessages = new TextArea();
    private final TextArea zoneJournal = new TextArea();
    private final CheckBox abonnementTableau = new CheckBox("Abonné au tableau de bord");
    private final CheckBox abonnementClient = new CheckBox("Abonné au service client");

    public static void main(String[] args) {
        launch(args);
        if (Arrays.asList(args).contains("--smoke") && !smokeReussi) {
            System.exit(1);
        }
    }

    static boolean smokeReussi() {
        return smokeReussi;
    }

    @Override
    public void start(Stage stage) {
        BorderPane racine = new BorderPane();
        racine.setTop(creerEntete());
        SplitPane centre = new SplitPane(creerPanneauGauche(), creerPanneauDroit());
        centre.setDividerPositions(0.6);
        racine.setCenter(centre);
        racine.setBottom(creerPied());

        Scene scene = new Scene(racine, 1280, 860);
        stage.setTitle("Logistique ENSET - Expéditions");
        stage.setScene(scene);
        stage.show();
        rafraichir();

        Timeline rafraichissement = new Timeline(
                new KeyFrame(Duration.seconds(1), evenement -> rafraichirPanneaux()));
        rafraichissement.setCycleCount(Animation.INDEFINITE);
        rafraichissement.play();

        if (getParameters().getRaw().contains("--smoke")) {
            Platform.runLater(this::executerSmoke);
        }
    }

    private Region creerEntete() {
        Label titre = new Label("Logistique ENSET");
        titre.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        Label labelRole = new Label("Rôle :");
        choixRole.setItems(FXCollections.observableArrayList(AUCUN_ROLE, "AGENT", "CLIENT"));
        choixRole.setValue(AUCUN_ROLE);
        choixRole.getSelectionModel().selectedItemProperty().addListener(
                (observable, ancien, nouveau) -> {
                    try {
                        modele.definirRole(nouveau);
                        afficherMessage("Rôle appliqué : " + nouveau);
                    } catch (RuntimeException exception) {
                        afficherErreur(exception);
                        choixRole.setValue(ancien);
                    }
                });

        Region espace = new Region();
        HBox.setHgrow(espace, Priority.ALWAYS);
        HBox entete = new HBox(10, titre, espace, labelRole, choixRole);
        entete.setAlignment(Pos.CENTER_LEFT);
        entete.setPadding(new Insets(12));
        entete.setStyle("-fx-background-color: #e8eef7;");
        return entete;
    }

    private Region creerPanneauGauche() {
        VBox contenu = new VBox(10);
        contenu.setPadding(new Insets(10));

        contenu.getChildren().addAll(
                titreSection("Expédition"),
                creerFormulaireExpedition(),
                new Separator(),
                titreSection("Sites"),
                creerFormulaireSite(),
                listeSites(),
                new Separator(),
                titreSection("Tronçons"),
                creerFormulaireTroncon(),
                tableauTroncons(),
                actionsTroncons(),
                new Separator(),
                indicateurs(),
                actionsEtat());

        ScrollPane defilement = new ScrollPane(contenu);
        defilement.setFitToWidth(true);
        return defilement;
    }

    private Region creerFormulaireExpedition() {
        Label reference = new Label("Référence");
        Label poids = new Label("Poids (kg)");
        Button creer = new Button("Créer l'expédition");
        creer.setOnAction(evenement -> executer("Création de l'expédition", () -> {
            modele.creerExpedition(champReference.getText(), lireNombre(champPoids, "poids"));
            troncons.clear();
            abonnementTableau.setSelected(false);
            abonnementClient.setSelected(false);
            combosSites();
        }));

        GridPane grille = grille();
        grille.add(reference, 0, 0);
        grille.add(champReference, 1, 0);
        grille.add(poids, 0, 1);
        grille.add(champPoids, 1, 1);
        grille.add(creer, 1, 2);
        return grille;
    }

    private Region creerFormulaireSite() {
        comboTypeSite.setItems(FXCollections.observableArrayList(TypeSite.values()));
        comboTypeSite.setValue(TypeSite.DEPOT);
        Button ajouter = new Button("Ajouter le site");
        ajouter.setOnAction(evenement -> executer("Ajout du site", () -> {
            Site site = modele.creerSite(
                    champCodeSite.getText(),
                    champNomSite.getText(),
                    comboTypeSite.getValue());
            sites.add(site);
            combosSites();
            champCodeSite.clear();
            champNomSite.clear();
        }));

        GridPane grille = grille();
        grille.add(new Label("Code"), 0, 0);
        grille.add(champCodeSite, 1, 0);
        grille.add(new Label("Nom"), 0, 1);
        grille.add(champNomSite, 1, 1);
        grille.add(new Label("Type"), 0, 2);
        grille.add(comboTypeSite, 1, 2);
        grille.add(ajouter, 1, 3);
        return grille;
    }

    private Region listeSites() {
        ListView<Site> liste = new ListView<>(sites);
        liste.setPrefHeight(90);
        return liste;
    }

    private Region creerFormulaireTroncon() {
        comboPolitique.setItems(FXCollections.observableArrayList("STANDARD", "EXPRESS", "LEGACY"));
        comboPolitique.setValue("STANDARD");
        combosSites();

        Button ajouter = new Button("Ajouter le tronçon");
        ajouter.setOnAction(evenement -> executer("Ajout du tronçon", () -> {
            modele.ajouterTroncon(
                    comboDepart.getValue(),
                    comboArrivee.getValue(),
                    lireNombre(champDistance, "distance"),
                    comboPolitique.getValue());
            rafraichirTroncons();
            selectionnerDernierTroncon();
        }));

        GridPane grille = grille();
        grille.add(new Label("Départ"), 0, 0);
        grille.add(comboDepart, 1, 0);
        grille.add(new Label("Arrivée"), 0, 1);
        grille.add(comboArrivee, 1, 1);
        grille.add(new Label("Distance (km)"), 0, 2);
        grille.add(champDistance, 1, 2);
        grille.add(new Label("Politique"), 0, 3);
        grille.add(comboPolitique, 1, 3);
        grille.add(ajouter, 1, 4);
        return grille;
    }

    private Region tableauTroncons() {
        TableColumn<Troncon, String> depart = new TableColumn<>("Départ");
        depart.setCellValueFactory(donnees ->
                new ReadOnlyStringWrapper(donnees.getValue().getDepart().getCode()));

        TableColumn<Troncon, String> arrivee = new TableColumn<>("Arrivée");
        arrivee.setCellValueFactory(donnees ->
                new ReadOnlyStringWrapper(donnees.getValue().getArrivee().getCode()));

        TableColumn<Troncon, String> distance = new TableColumn<>("km");
        distance.setCellValueFactory(donnees ->
                new ReadOnlyStringWrapper(String.valueOf(donnees.getValue().getDistanceKm())));
        distance.setPrefWidth(55);

        TableColumn<Troncon, String> politique = new TableColumn<>("Politique");
        politique.setCellValueFactory(donnees ->
                new ReadOnlyStringWrapper(modele.textePolitique(donnees.getValue())));

        TableColumn<Troncon, String> options = new TableColumn<>("Options");
        options.setCellValueFactory(donnees ->
                new ReadOnlyStringWrapper(modele.texteOptions(donnees.getValue())));

        TableColumn<Troncon, String> cout = new TableColumn<>("Coût");
        cout.setCellValueFactory(donnees ->
                new ReadOnlyStringWrapper(modele.texteCoutTroncon(donnees.getValue())));

        tableTroncons.setItems(troncons);
        tableTroncons.getColumns().addAll(depart, arrivee, distance, politique, options, cout);
        tableTroncons.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tableTroncons.setPrefHeight(210);
        return tableTroncons;
    }

    private Region actionsTroncons() {
        Button suivi = new Button("+ Suivi renforcé");
        suivi.setOnAction(evenement -> executer("Ajout de l'option suivi", () ->
                modele.ajouterOption(tronconSelectionne(), "SUIVI")));

        Button manutention = new Button("+ Manutention spéciale");
        manutention.setOnAction(evenement -> executer("Ajout de l'option manutention", () ->
                modele.ajouterOption(tronconSelectionne(), "MANUTENTION")));

        comboNouvellePolitique.setItems(
                FXCollections.observableArrayList("STANDARD", "EXPRESS", "LEGACY"));
        comboNouvellePolitique.setValue("EXPRESS");
        Button remplacer = new Button("Remplacer la politique");
        remplacer.setOnAction(evenement -> executer("Remplacement de politique", () ->
                modele.remplacerPolitique(tronconSelectionne(), comboNouvellePolitique.getValue())));

        Button retirer = new Button("Retirer le dernier");
        retirer.setOnAction(evenement -> executer("Retrait du dernier tronçon", () -> {
            modele.retirerDernierTroncon();
            rafraichirTroncons();
        }));

        HBox options = new HBox(8, suivi, manutention);
        HBox politique = new HBox(8, comboNouvellePolitique, remplacer, retirer);
        VBox actions = new VBox(8, options, politique);
        return actions;
    }

    private Region indicateurs() {
        labelEtat.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        labelTotal.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #0d47a1;");
        HBox total = new HBox(8, new Label("Total :"), labelTotal);
        total.setAlignment(Pos.CENTER_LEFT);
        return new VBox(6, new HBox(8, new Label("État :"), labelEtat), total);
    }

    private Region actionsEtat() {
        Button expedier = new Button("Expédier");
        expedier.setOnAction(evenement -> executer("Expédition", modele::expedier));

        Button confirmer = new Button("Confirmer la livraison");
        confirmer.setOnAction(evenement -> executer("Confirmation de livraison",
                modele::confirmerLivraison));

        HBox boutons = new HBox(8, expedier, confirmer);
        boutons.setAlignment(Pos.CENTER_LEFT);
        return boutons;
    }

    private Region creerPanneauDroit() {
        zoneEvenements.setEditable(false);
        zoneEvenements.setWrapText(true);
        zoneEvenements.setPrefRowCount(8);

        zoneMessages.setEditable(false);
        zoneMessages.setWrapText(true);
        zoneMessages.setPrefRowCount(6);

        zoneJournal.setEditable(false);
        zoneJournal.setWrapText(false);
        zoneJournal.setPrefRowCount(12);
        zoneJournal.setStyle("-fx-font-family: 'monospace'; -fx-font-size: 11px;");

        abonnementTableau.setOnAction(evenement -> basculerAbonnement(true));
        abonnementClient.setOnAction(evenement -> basculerAbonnement(false));

        TitledPane panneauTableau = new TitledPane("Tableau de bord",
                new VBox(6, abonnementTableau, zoneEvenements));
        TitledPane panneauClient = new TitledPane("Service info client",
                new VBox(6, abonnementClient, zoneMessages));
        TitledPane panneauJournal = new TitledPane("Journal des appels",
                new VBox(6, zoneJournal));
        panneauJournal.setExpanded(true);

        VBox panneaux = new VBox(8, panneauTableau, panneauClient, panneauJournal);
        panneaux.setPadding(new Insets(10));
        VBox.setVgrow(panneauJournal, Priority.ALWAYS);
        return panneaux;
    }

    private Region creerPied() {
        labelMessage.setText("Prêt.");
        labelMessage.setStyle("-fx-text-fill: #424242;");
        HBox pied = new HBox(labelMessage);
        pied.setPadding(new Insets(8, 12, 8, 12));
        pied.setStyle("-fx-background-color: #f5f5f5; -fx-border-color: #d0d0d0; -fx-border-width: 1 0 0 0;");
        return pied;
    }

    private void basculerAbonnement(boolean tableau) {
        try {
            if (tableau) {
                modele.abonnerTableauDeBord(abonnementTableau.isSelected());
            } else {
                modele.abonnerServiceClient(abonnementClient.isSelected());
            }
            afficherMessage(tableau
                    ? "Tableau de bord " + (abonnementTableau.isSelected() ? "abonné" : "désabonné")
                    : "Service client " + (abonnementClient.isSelected() ? "abonné" : "désabonné"));
            rafraichirPanneaux();
        } catch (RuntimeException exception) {
            afficherErreur(exception);
            if (tableau) {
                abonnementTableau.setSelected(!abonnementTableau.isSelected());
            } else {
                abonnementClient.setSelected(!abonnementClient.isSelected());
            }
        }
    }

    private Troncon tronconSelectionne() {
        Troncon troncon = tableTroncons.getSelectionModel().getSelectedItem();
        if (troncon == null) {
            throw new IllegalStateException("Sélectionnez d'abord un tronçon");
        }
        return troncon;
    }

    private void executer(String description, Runnable action) {
        try {
            action.run();
            afficherMessage(description + " : OK");
            rafraichir();
        } catch (RuntimeException exception) {
            afficherErreur(exception);
        }
    }

    private void afficherMessage(String message) {
        labelMessage.setStyle("-fx-text-fill: #1b5e20;");
        labelMessage.setText(message);
    }

    private void afficherErreur(RuntimeException exception) {
        labelMessage.setStyle("-fx-text-fill: #b71c1c;");
        labelMessage.setText(exception.getClass().getSimpleName() + " : " + exception.getMessage());
    }

    private double lireNombre(TextField champ, String libelle) {
        try {
            return Double.parseDouble(champ.getText().trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Valeur numérique invalide pour le " + libelle);
        }
    }

    private void combosSites() {
        comboDepart.setItems(sites);
        comboArrivee.setItems(sites);
        if (!sites.isEmpty() && comboDepart.getValue() == null) {
            comboDepart.setValue(sites.get(0));
        }
        if (sites.size() > 1 && comboArrivee.getValue() == null) {
            comboArrivee.setValue(sites.get(1));
        }
    }

    private void rafraichir() {
        labelEtat.setText(modele.texteEtat());
        labelTotal.setText(modele.texteCout());
        if (modele.expedition() == null) {
            troncons.clear();
        } else {
            rafraichirTroncons();
        }
        rafraichirPanneaux();
    }

    private void rafraichirTroncons() {
        if (modele.expedition() != null) {
            troncons.setAll(modele.troncons());
        } else {
            troncons.clear();
        }
        tableTroncons.refresh();
        if (!troncons.isEmpty() && tableTroncons.getSelectionModel().getSelectedItem() == null) {
            tableTroncons.getSelectionModel().selectLast();
        }
        labelTotal.setText(modele.texteCout());
        labelEtat.setText(modele.texteEtat());
    }

    private void rafraichirPanneaux() {
        zoneEvenements.setText(modele.texteEvenements());
        zoneMessages.setText(modele.texteMessagesClient());
        zoneJournal.setText(modele.texteJournal());
        zoneJournal.setScrollTop(Double.MAX_VALUE);
    }

    private void selectionnerDernierTroncon() {
        if (!troncons.isEmpty()) {
            tableTroncons.getSelectionModel().selectLast();
        }
    }

    private GridPane grille() {
        GridPane grille = new GridPane();
        grille.setHgap(8);
        grille.setVgap(6);
        return grille;
    }

    private Label titreSection(String texte) {
        Label label = new Label(texte);
        label.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        return label;
    }

    private void executerSmoke() {
        try {
            modele.creerExpedition("COL-SMOKE", 2);
            Site casablanca = modele.creerSite("CAS", "Casablanca", TypeSite.DEPOT);
            Site rabat = modele.creerSite("RAB", "Rabat", TypeSite.CENTRE_DE_TRI);
            Site kenitra = modele.creerSite("KEN", "Kenitra", TypeSite.POINT_RELAIS);
            modele.ajouterTroncon(casablanca, rabat, 90, "STANDARD");
            modele.ajouterTroncon(rabat, kenitra, 45, "STANDARD");
            modele.abonnerTableauDeBord(true);
            modele.abonnerServiceClient(true);
            modele.definirRole("AGENT");
            modele.expedier();
            modele.confirmerLivraison();
            rafraichir();

            if (!"Livrée (LIVREE)".equals(labelEtat.getText())) {
                throw new IllegalStateException("Etat inattendu : " + labelEtat.getText());
            }
            if (!"26.80 DH".equals(labelTotal.getText())) {
                throw new IllegalStateException("Cout inattendu : " + labelTotal.getText());
            }
            if (modele.evenementsTableauDeBord().size() != 2) {
                throw new IllegalStateException("Evenements inattendus");
            }
            System.out.println("SMOKE OK - interface initialisee, cout 26.80 DH, etat Livrée");
            Platform.exit();
        } catch (RuntimeException exception) {
            smokeReussi = false;
            System.err.println("SMOKE FAILED - " + exception);
            exception.printStackTrace();
            Platform.exit();
        }
    }
}
