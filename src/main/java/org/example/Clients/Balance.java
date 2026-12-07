package org.example.Clients;

import org.example.AppResources.Verification;
import org.example.Database.DataBaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Balance {
    private final Connection connection;
    private final Verification verification;

    public Balance() {
        this.connection = DataBaseManager.getInstance().getConnection();
        this.verification = new Verification();
    }

    public Balance(Connection connection, Verification verification) {
        this.connection = connection;
        this.verification = verification;
    }

    public boolean checksolde(String iban) {
        if (connection == null || !verification.verifyIban(iban)) {
            System.out.println("Ungültige IBAN oder fehlende Datenbankverbindung.");
            return false;
        }
        String sql = "SELECT solde FROM Compte WHERE iban = ?";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, iban);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    int solde = resultSet.getInt("solde");
                    System.out.println("Aktueller Kontostand: " + solde + " EUR");
                    return true;
                }
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return false;
    }
}
