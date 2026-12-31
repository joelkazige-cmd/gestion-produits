package org.example.gestionproduits;

import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.concurrent.Task;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;



public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) {
        TextField champNom = new TextField();
        champNom.setPromptText("Nom du produit");
        Label message = new Label();
        TableView<String> tableau = new TableView<>();
        TableColumn<String, String> colNom = new TableColumn<>("Nom");
        colNom.setCellValueFactory(d -> new SimpleStringProperty(d.getValue()));
        tableau.getColumns().add(colNom);
        BaseDeDonnees.creerTable();
        tableau.getItems().addAll(BaseDeDonnees.lire());

        Button ajouter = new Button("Ajouter");
        ajouter.setOnAction(e -> {
            tableau.getItems().add(champNom.getText());
            message.setText("Produit:" + champNom.getText());
            BaseDeDonnees.ajouter(champNom.getText());
            champNom.clear();

        });
        Button supprimer = new Button("Supprimer");
        supprimer.setOnAction(e -> {
            String choix = tableau.getSelectionModel().getSelectedItem();
            tableau.getItems().remove(choix);
            BaseDeDonnees.supprimer(choix);
        });
        Button modifier = new Button("Modifier");
        modifier.setOnAction(e -> {
            int index = tableau.getSelectionModel().getSelectedIndex();
            String nouveau = champNom.getText();
            if (index >= 0 && !nouveau.isBlank()) {
                String ancien = tableau.getItems().get(index);
                tableau.getItems().set(index, nouveau);
                BaseDeDonnees.modifier(ancien, nouveau);
                champNom.clear();
            }
        });
        Button charger =new Button("Charger");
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
        rapport.setOnAction(e -> {
            StringBuilder texte = new StringBuilder();
            texte.append("Nombre de produits : ")
                    .append(tableau.getItems().size())
                    .append("\n\n");
            for (String nom : tableau.getItems()) {
                texte.append("- ").append(nom).append("\n");
            }

            TextArea zone = new TextArea(texte.toString());
            zone.setEditable(false);

            Alert fenetre = new Alert(Alert.AlertType.INFORMATION);
            fenetre.setTitle("Rapport");
            fenetre.setHeaderText("Rapport des produits");
            fenetre.getDialogPane().setContent(zone);
            fenetre.showAndWait();
        });
        Label titre = new Label("Gestion des produits");
        titre.getStyleClass().add("titre");
        ajouter.getStyleClass().add("ajout");
        supprimer.getStyleClass().add("suppression");
        colNom.prefWidthProperty().bind(tableau.widthProperty().subtract(20));
        javafx.scene.layout.HBox boutons = new javafx.scene.layout.HBox(8, ajouter, modifier, supprimer, charger, rapport);
        VBox racine = new VBox(12, titre, champNom, boutons, message, tableau);
        racine.setStyle("-fx-padding: 20;");
        VBox.setVgrow(tableau, javafx.scene.layout.Priority.ALWAYS);
        Scene scene = new Scene(racine, 600, 540);
        scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
        stage.setScene(scene);
            stage.setTitle("Gestion des produits");
            stage.show();
        }
}
