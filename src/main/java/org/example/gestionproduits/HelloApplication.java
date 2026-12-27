package org.example.gestionproduits;

import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import javax.swing.*;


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
        VBox racine = new VBox(10, champNom, ajouter, modifier,supprimer, message, tableau);

        stage.setScene(new Scene(racine, 400, 500));
        stage.setTitle("Ma fenêtre");
        stage.show();
    }
}
