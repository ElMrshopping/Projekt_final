package org.example.Clients;

import org.example.AppResources.Verification;
import org.example.Client;
import org.example.Database.DataBaseManager;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Registration {
    private final Connection conn;
    private final Verification verification;

    public Registration() {
        this.conn = DataBaseManager.getInstance().getConnection();
        this.verification = new Verification();
    }

    public Registration(Connection conn, Verification verification) {
        this.conn = conn;
        this.verification = verification;
    }

    public boolean enregistrement(Client client) throws SQLException {
        if (conn == null || client == null) {
            System.out.println("Datenbankverbindung nicht verfügbar.");
            return false;
        }
        if (verification.verifyEmailExiste(client.getEmail())) {
            return false;
        }

        String insert = "INSERT INTO Client (pin, nom, prenom, email, telephone, date_naissance) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement p = conn.prepareStatement(insert)) {
            String pinHash = BCrypt.hashpw(client.getPin(), BCrypt.gensalt());
            p.setString(1, pinHash);
            p.setString(2, client.getNom());
            p.setString(3, client.getPrenom());
            p.setString(4, client.getEmail());
            p.setString(5, client.getNumero_telephone());
            p.setString(6, Date.valueOf(client.getDate_naissance()).toString());
            p.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }
}
