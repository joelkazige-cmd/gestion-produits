package org.example.gestionproduits;

import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.concurrent.Task;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.print.PrinterJob;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.ColumnConstraints;

public class HelloApplication extends Application {
    private final TextField champNom = new TextField();
    private final TextField champQuantite = new TextField();
    private final TextField champPrix = new TextField();
    private final Label message = new Label();
    private final TableView<Produit> tableau = new TableView<>();

    @Override
    public void start(Stage stage) {
        champNom.setPromptText("Nom du produit");
        champQuantite.setPromptText("Quantité");
        champPrix.setPromptText("Prix unitaire");

        TableColumn<Produit, String> colNom = new TableColumn<>("Nom");
        colNom.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().nom()));
        colNom.setPrefWidth(260);
        TableColumn<Produit, String> colQuantite = new TableColumn<>("Quantité");
        colQuantite.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().quantite())));
        colQuantite.setPrefWidth(130);
        TableColumn<Produit, String> colPrix = new TableColumn<>("Prix");
        colPrix.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().prix())));
        colPrix.setPrefWidth(150);
        tableau.getColumns().add(colNom);
        tableau.getColumns().add(colQuantite);
        tableau.getColumns().add(colPrix);

        BaseDeDonnees.creerTable();
        recharger();

        tableau.getSelectionModel().selectedItemProperty().addListener((obs, avant, p) -> {
            if (p != null) {
                champNom.setText(p.nom());
                champQuantite.setText(String.valueOf(p.quantite()));
                champPrix.setText(String.valueOf(p.prix()));
            }
        });

        Button ajouter = new Button("Ajouter");
        ajouter.setOnAction(e -> enregistrer(null));

        Button modifier = new Button("Modifier");
        modifier.setOnAction(e -> {
            Produit choix = tableau.getSelectionModel().getSelectedItem();
            if (choix != null) enregistrer(choix);
        });

        Button supprimer = new Button("Supprimer");
        supprimer.setOnAction(e -> {
            Produit choix = tableau.getSelectionModel().getSelectedItem();
            if (choix != null) {
                BaseDeDonnees.supprimer(choix.id());
                recharger();
            }
        });

        Button charger = new Button("Charger");
        charger.setOnAction(e -> {
            Task<String> tache = new Task<>() {
                @Override
                protected String call() throws Exception {
                    Thread.sleep(3000);
                    return "Terminé";
                }
            };
            tache.setOnSucceeded(ev -> {
                charger.setText(tache.getValue());
                charger.setDisable(false);
            });
            charger.setDisable(true);
            new Thread(tache).start();
        });

        Button rapport = new Button("Rapport");
        rapport.setOnAction(e -> afficherRapport());

        Label titre = new Label("Gestion des produits");
        titre.getStyleClass().add("titre");
        ajouter.getStyleClass().add("ajout");
        supprimer.getStyleClass().add("suppression");

        HBox boutons = new HBox(8, ajouter, modifier, supprimer, charger, rapport);
        VBox racine = new VBox(12, titre, champNom, champQuantite, champPrix, boutons, message, tableau);
        racine.setStyle("-fx-padding: 20;");
        VBox.setVgrow(tableau, Priority.ALWAYS);

        Scene scene = new Scene(racine, 600, 620);
        scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
        stage.setScene(scene);
        stage.setTitle("Gestion des produits");
        stage.show();
    }

    private void enregistrer(Produit existant) {
        try {
            String nom = champNom.getText().trim();
            int quantite = Integer.parseInt(champQuantite.getText().trim());
            double prix = Double.parseDouble(champPrix.getText().trim().replace(',', '.'));
            if (nom.isEmpty() || quantite < 0 || prix < 0) {
                message.setText("Vérifie le nom, la quantité et le prix.");
                return;
            }
            if (existant == null) {
                BaseDeDonnees.ajouter(nom, quantite, prix);
            } else {
                BaseDeDonnees.modifier(existant.id(), nom, quantite, prix);
            }
            recharger();
            champNom.clear();
            champQuantite.clear();
            champPrix.clear();
            message.setText("Produit enregistré : " + nom);
        } catch (NumberFormatException ex) {
            message.setText("La quantité et le prix doivent être des nombres.");
        }
    }

    private void recharger() {
        tableau.getItems().setAll(BaseDeDonnees.lire());
    }

    private void afficherRapport() {
        double total = 0;
        StringBuilder liste = new StringBuilder();
        for (Produit p : tableau.getItems()) {
            total += p.quantite() * p.prix();
            liste.append("- ").append(p.nom())
                    .append(" : ").append(p.quantite())
                    .append(" x ").append(p.prix());
            if (p.quantite() < 5) liste.append("  (à racheter)");
            liste.append("\n");
        }
        TextArea zone = new TextArea("Nombre de produits : " + tableau.getItems().size()
                + "\nValeur du stock : " + total + "\n\n" + liste);
        zone.setEditable(false);

        Alert fenetre = new Alert(Alert.AlertType.INFORMATION);
        fenetre.setTitle("Rapport");
        fenetre.setHeaderText("Rapport des produits");
        fenetre.getDialogPane().setContent(zone);
        ButtonType imprimer = new ButtonType("Imprimer / PDF");
        fenetre.getButtonTypes().setAll(imprimer, ButtonType.CLOSE);
        if (fenetre.showAndWait().orElse(ButtonType.CLOSE) == imprimer) {
            imprimerRapport();
        }
    }

    private void imprimerRapport() {
        PrinterJob tache = PrinterJob.createPrinterJob();
        if (tache == null || !tache.showPrintDialog(null)) return;

        double largeur = tache.getJobSettings().getPageLayout().getPrintableWidth();
        var produits = tableau.getItems();
        double total = produits.stream().mapToDouble(p -> p.quantite() * p.prix()).sum();
        boolean reussi = true;

        for (int debut = 0; reussi && (debut == 0 || debut < produits.size()); debut += 25) {
            GridPane grille = new GridPane();
            for (int part : new int[]{40, 15, 20, 25}) {
                ColumnConstraints col = new ColumnConstraints();
                col.setPercentWidth(part);
                grille.getColumnConstraints().add(col);
            }
            String entete = "-fx-background-color: #2c3e66; -fx-text-fill: white; -fx-font-weight: bold;";
            grille.addRow(0, cellule("Produit", entete), cellule("Quantité", entete),
                    cellule("Prix", entete), cellule("Montant", entete));

            for (int i = debut; i < Math.min(debut + 25, produits.size()); i++) {
                Produit p = produits.get(i);
                String fond = "-fx-background-color: " + (i % 2 == 0 ? "#f0f2f7;" : "white;");
                if (p.quantite() < 5) fond = "-fx-background-color: #fde2e1;";
                grille.addRow(grille.getRowCount(), cellule(p.nom(), fond),
                        cellule(String.valueOf(p.quantite()), fond),
                        cellule(nombre(p.prix()), fond),
                        cellule(nombre(p.quantite() * p.prix()), fond));
            }

            Label titre = new Label("Rapport des produits");
            titre.setStyle("-fx-font-size: 22; -fx-font-weight: bold; -fx-text-fill: #2c3e66;");
            VBox page = new VBox(12, titre,
                    new Label("Date : " + java.time.LocalDate.now()
                            .format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"))),
                    grille);
            if (debut + 25 >= produits.size()) {
                Label fin = new Label("Valeur totale du stock : " + nombre(total));
                fin.setStyle("-fx-font-size: 15; -fx-font-weight: bold;");
                page.getChildren().add(fin);
            }
            page.setMinWidth(largeur);
            page.setMaxWidth(largeur);
            new Scene(page);
            page.applyCss();
            page.resize(largeur, page.prefHeight(largeur));
            page.layout();
            reussi = tache.printPage(page);
        }
        if (reussi) tache.endJob();
        message.setText(reussi ? "Rapport envoyé à l'impression." : "Échec de l'impression.");
    }

    private Label cellule(String texte, String style) {
        Label l = new Label(texte);
        l.setMaxWidth(Double.MAX_VALUE);
        l.setStyle(style + " -fx-padding: 6;");
        return l;
    }

    private String nombre(double valeur) {
        return String.format(java.util.Locale.FRANCE, "%,.2f", valeur);
    }
}