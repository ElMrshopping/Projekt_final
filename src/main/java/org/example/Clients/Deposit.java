package org.example.Clients;

import org.example.AppResources.Generate_Recu;
import org.example.AppResources.Verification;
import org.example.Database.DataBaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class Deposit {
    private final Connection conn;
    private final Verification verification;
    private final Generate_Recu generate_recu;

    public Deposit() {
        this.conn = DataBaseManager.getInstance().getConnection();
        this.verification = new Verification();
        this.generate_recu = new Generate_Recu();
    }

    public Deposit(Connection connection, Verification verification, Generate_Recu generate_recu) {
        this.conn = connection;
        this.verification = verification;
        this.generate_recu = generate_recu;
    }

    public boolean deposit(String iban, int montant) {
        if (montant <= 0) {
            System.out.println("Der Einzahlungsbetrag muss größer als 0 sein!");
            return false;
        }
        if (!verification.verifyIban(iban)) {
            System.out.println("Ungültige IBAN!");
            return false;
        }
        if (conn == null) {
            System.out.println("Verbindung zur Datenbank fehlgeschlagen.");
            return false;
        }

        String req = "SELECT solde FROM Compte WHERE iban = ?";
        String sql = "UPDATE Compte SET solde = ? WHERE iban = ?";
        try (PreparedStatement statement = conn.prepareStatement(sql);
             PreparedStatement statement2 = conn.prepareStatement(req)) {
            statement2.setString(1, iban);
            try (ResultSet result = statement2.executeQuery()) {
                if (result.next()) {
                    int ancienSolde = result.getInt("solde");
                    int nouveauSolde = ancienSolde + montant;
                    statement.setInt(1, nouveauSolde);
                    statement.setString(2, iban);
                    statement.executeUpdate();
                    boolean resultat = generate_recu.generer_recu(montant, iban);
                    if (resultat) {
                        System.out.println("Einzahlungsbeleg erfolgreich erstellt!");
                    }
                    return true;
                }
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
            return false;
        }
        return false;
    }
}
