package org.example.Database;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class Modele {
    public void init() {
        Connection conn = DataBaseManager.getInstance().getConnection();
        if (conn != null) {
            try (Statement stmt = conn.createStatement()) {
                String client = "CREATE TABLE IF NOT EXISTS Client (" +
                        "pin VARCHAR(255) PRIMARY KEY NOT NULL, " +
                        "nom VARCHAR(255) NOT NULL, " +
                        "prenom VARCHAR(255) NOT NULL, " +
                        "email VARCHAR(255) NOT NULL UNIQUE, " +
                        "telephone CHAR(16) NOT NULL, " +
                        "date_naissance TEXT NOT NULL)";

                String compte = "CREATE TABLE IF NOT EXISTS Compte (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "iban VARCHAR(22) NOT NULL UNIQUE, " +
                        "solde BIGINT DEFAULT 0, " +
                        "type VARCHAR(255) NOT NULL, " +
                        "block BOOLEAN DEFAULT false, " +
                        "created_at TEXT NOT NULL, " +
                        "pin_client VARCHAR(255) NOT NULL, " +
                        "FOREIGN KEY (pin_client) REFERENCES Client(pin) ON DELETE CASCADE)";

                stmt.execute(client);
                stmt.execute(compte);
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }
        }
    }
}
