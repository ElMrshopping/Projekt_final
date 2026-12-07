package org.example.AppResources;

import org.example.Database.DataBaseManager;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Verification {
    private final Connection conn;

    public Verification() {
        this.conn = DataBaseManager.getInstance().getConnection();
    }

    public Verification(Connection conn) {
        this.conn = conn;
    }

    public boolean verifyIban(String iban) {
        if (iban == null || iban.isBlank() || conn == null) {
            return false;
        }
        String sql = "SELECT iban FROM Compte WHERE iban = ?";
        try (PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setString(1, iban);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    public boolean verifyEmailExiste(String email) {
        if (email == null || email.isBlank() || conn == null) {
            return false;
        }
        String sql = "SELECT email FROM Client WHERE email = ?";
        try (PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet res = statement.executeQuery()) {
                return res.next();
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    public boolean verifyPinWithiban(String iban, String pin) {
        if (iban == null || pin == null || conn == null) {
            return false;
        }
        String req = "SELECT pin_client FROM Compte WHERE iban = ?";
        try (PreparedStatement statement = conn.prepareStatement(req)) {
            statement.setString(1, iban);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return false;
                }
                String hashPin = resultSet.getString("pin_client");
                return hashPin != null && BCrypt.checkpw(pin, hashPin);
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    public boolean verifySoldo(int montant, String iban) {
        if (montant <= 0 || iban == null || conn == null) {
            return false;
        }
        String req = "SELECT solde FROM Compte WHERE iban = ?";
        try (PreparedStatement statement = conn.prepareStatement(req)) {
            statement.setString(1, iban);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    int solde = resultSet.getInt(1);
                    return solde >= montant;
                }
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return false;
    }

    public boolean verifyTelefon(String telefon) {
        if (telefon == null) {
            return false;
        }
        return telefon.matches("^\\+?\\d{10,15}$");
    }
}
