package org.example.gestionproduits;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BaseDeDonnees {
    private static final String URL = "jdbc:sqlite:" + System.getProperty("user.home") + "/gestion.db";

    public static void creerTable() {
        executer("CREATE TABLE IF NOT EXISTS article (id INTEGER PRIMARY KEY, nom TEXT NOT NULL)");
        ajouterColonne("quantite", "INTEGER NOT NULL DEFAULT 0");
        ajouterColonne("prix", "REAL NOT NULL DEFAULT 0");
        ajouterColonne("devise", "TEXT NOT NULL DEFAULT 'USD'");
    }

    private static void ajouterColonne(String colonne, String type) {
        try (Connection c = DriverManager.getConnection(URL);
             ResultSet rs = c.getMetaData().getColumns(null, null, "article", colonne)) {
            if (!rs.next()) {
                try (Statement st = c.createStatement()) {
                    st.executeUpdate("ALTER TABLE article ADD COLUMN " + colonne + " " + type);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public static void ajouter(String nom, int quantite, double prix, String devise) {
        executer("INSERT INTO article (nom, quantite, prix, devise) VALUES (?, ?, ?, ?)",
                nom, quantite, prix, devise);
    }

    public static void modifier(int id, String nom, int quantite, double prix, String devise) {
        executer("UPDATE article SET nom=?, quantite=?, prix=?, devise=? WHERE id=?",
                nom, quantite, prix, devise, id);
    }

    public static void supprimer(int id) {
        executer("DELETE FROM article WHERE id=?", id);
    }

    public static List<Produit> lire() {
        List<Produit> produits = new ArrayList<>();
        try (Connection c = DriverManager.getConnection(URL);
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT id, nom, quantite, prix, devise FROM article")) {
            while (rs.next()) {
                produits.add(new Produit(rs.getInt("id"), rs.getString("nom"),
                        rs.getInt("quantite"), rs.getDouble("prix"), rs.getString("devise")));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return produits;
    }

    private static void executer(String sql, Object... valeurs) {
        try (Connection c = DriverManager.getConnection(URL);
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < valeurs.length; i++) {
                ps.setObject(i + 1, valeurs[i]);
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}