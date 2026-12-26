module org.example.gestionproduits {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;


    opens org.example.gestionproduits to javafx.fxml;
    exports org.example.gestionproduits;
    requires java.sql;
    requires org.xerial.sqlitejdbc;
}