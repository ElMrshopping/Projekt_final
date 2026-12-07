package org.example;

import org.example.AppResources.Client_Print;
import org.example.Clients.Account;
import org.example.Clients.Registration;
import org.example.Database.Modele;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.sql.SQLException;
import java.time.LocalDateTime;

public class ATM {
    public static void main(String[] args) throws IOException {
        new Modele().init();

        System.out.println("Willkommen bei Express Bank");
        System.out.println("Sind Sie schon registriert?");
        System.out.println("Bitte wählen Sie eine Antwort (Ja/Nein):");

        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        String antwort = reader.readLine();
        if (antwort == null) {
            return;
        }

        if (antwort.equalsIgnoreCase("Nein")) {
            try {
                Client_Print clientPrint = new Client_Print();
                Client client = clientPrint.print();
                if (client != null) {
                    boolean registration = new Registration().enregistrement(client);
                    if (!registration) {
                        System.out.println("Sie sind bereits registriert!");
                    } else {
                        System.out.println("Registrierung erfolgreich!");
                        System.out.println("Um Ihr Bankkonto zu eröffnen, brauchen wir noch eine Information:");
                        System.out.println("Welchen Kontotyp möchten Sie? (Sparkonto/Girokonto/Depotkonto)");
                        String type = reader.readLine();
                        if (type != null && !type.trim().isEmpty()) {
                            String iban = new Account().createAccount(type.trim(), LocalDateTime.now(), client);
                            System.out.println("Hier ist Ihre IBAN: " + iban);
                            clientPrint.option();
                        }
                    }
                }
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }
        } else if (antwort.equalsIgnoreCase("Ja")) {
            new Client_Print().option();
        } else {
            System.out.println("Ungültige Eingabe. Bitte 'Ja' oder 'Nein' eingeben.");
        }
    }
}
