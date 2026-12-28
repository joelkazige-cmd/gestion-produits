package org.example.gestionproduits;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BaseDeDonnees {
    private static final String URL = "jdbc:sqlite:"+System.getProperty("user.home")+"/gestion.db";

    public static void creerTable() {
        executer("CREATE TABLE IF NOT EXISTS article "
                + "(id INTEGER PRIMARY KEY, nom TEXT NOT NULL)");
    }

    public static void ajouter(String nom) {
        executer("INSERT INTO article (nom) VALUES (?)", nom);
    }
    public static void modifier(String ancien, String nouveau) {
        executer("UPDATE article SET nom=? WHERE id = "
                + "(SELECT id FROM article WHERE nom = ? LIMIT 1)", nouveau, ancien);
    }
    public static void supprimer(String nom) {
        executer("DELETE FROM article WHERE id = "
                + "(SELECT id FROM article WHERE nom = ? LIMIT 1)", nom);
    }

    public static List<String> lire() {
        List<String> noms = new ArrayList<>();
        try (Connection c = DriverManager.getConnection(URL);
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT nom FROM article")) {
            while (rs.next()) {
                noms.add(rs.getString("nom"));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return noms;
    }

    private static void executer(String sql, String... valeurs) {
        try (Connection c = DriverManager.getConnection(URL);
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < valeurs.length; i++) {
                ps.setString(i + 1, valeurs[i]);
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}