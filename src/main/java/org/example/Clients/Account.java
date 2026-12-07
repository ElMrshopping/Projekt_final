package org.example.Clients;

import org.example.AppResources.GenerateIban;
import org.example.Client;
import org.example.Database.DataBaseManager;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Account {
    private final Connection conn;
    private final GenerateIban generateIban;

    public Account() {
        this.conn = DataBaseManager.getInstance().getConnection();
        this.generateIban = new GenerateIban();
    }

    public Account(Connection conn, GenerateIban generateIban) {
        this.conn = conn;
        this.generateIban = generateIban;
    }

    public String createAccount(String type, LocalDateTime createdTime, Client client) {
        if (conn == null) {
            System.out.println("Datenbankverbindung nicht verfügbar.");
            return null;
        }
        String ibanGenerate = generateIban.generateIban();
        String insert = "INSERT INTO Compte (iban, type, created_at, pin_client) VALUES (?, ?, ?, ?)";

        try (PreparedStatement statement = conn.prepareStatement(insert)) {
            String pinHash = resolveClientPinHash(client);
            DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            String dateTime = createdTime.format(format);

            statement.setString(1, ibanGenerate);
            statement.setString(2, type);
            statement.setString(3, dateTime);
            statement.setString(4, pinHash);

            if (statement.executeUpdate() > 0) {
                System.out.println("Konto erfolgreich eröffnet!");
                return ibanGenerate;
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return null;
    }

    private String resolveClientPinHash(Client client) {
        String lookup = "SELECT pin FROM Client WHERE email = ?";
        try (PreparedStatement ps = conn.prepareStatement(lookup)) {
            ps.setString(1, client.getEmail());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("pin");
                }
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return BCrypt.hashpw(client.getPin(), BCrypt.gensalt());
    }
}
