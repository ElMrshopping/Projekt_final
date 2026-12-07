package org.example.AppResources;

import org.example.Client;
import org.example.Clients.Balance;
import org.example.Clients.Deposit;
import org.example.Clients.Withdrawal;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.time.DateTimeException;
import java.time.LocalDate;

public class Client_Print {
    private final BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));

    public Client print() throws IOException {
        Verification verification = new Verification();
        System.out.println("Für die Registrierung brauchen wir Ihre Daten!");

        while (true) {
            System.out.print("Nachname: ");
            String nachname = readLineSafe();
            System.out.print("Vorname: ");
            String vorname = readLineSafe();
            System.out.print("Telefonnummer (10–15 Ziffern, optional mit +): ");
            String telefonnummer = readLineSafe();
            System.out.print("E-Mail: ");
            String email = readLineSafe();
            System.out.print("PIN-Code: ");
            String pincode = readLineSafe();
            LocalDate geburtsdatum = readBirthDate();

            if (!nachname.isEmpty()
                    && !vorname.isEmpty()
                    && !email.isEmpty()
                    && !pincode.isEmpty()
                    && geburtsdatum != null
                    && verification.verifyTelefon(telefonnummer)) {
                return new Client(nachname, vorname, telefonnummer, pincode, email, geburtsdatum);
            }
            System.out.println("Ungültige oder unvollständige Eingaben. Bitte erneut versuchen.");
        }
    }

    private LocalDate readBirthDate() throws IOException {
        try {
            System.out.print("Geburtsjahr (z. B. 2000): ");
            int jahr = Integer.parseInt(readLineSafe());
            System.out.print("Geburtsmonat (1–12): ");
            int monat = Integer.parseInt(readLineSafe());
            System.out.print("Geburtstag (1–31): ");
            int tag = Integer.parseInt(readLineSafe());
            return LocalDate.of(jahr, monat, tag);
        } catch (NumberFormatException | DateTimeException e) {
            System.out.println("Ungültiges Geburtsdatum.");
            return null;
        }
    }

    private String readLineSafe() throws IOException {
        String line = reader.readLine();
        return line == null ? "" : line.trim();
    }

    public void option() {
        try {
            System.out.println("Was möchten Sie heute tun?");
            System.out.println("Bitte eine Option auswählen:");
            System.out.println("1. Einzahlung");
            System.out.println("2. Kontostand prüfen");
            System.out.println("3. Auszahlung");
            String option = readLineSafe();
            switch (option) {
                case "1":
                    System.out.print("IBAN eingeben: ");
                    String iban = readLineSafe();
                    System.out.print("Betrag eingeben (in €): ");
                    int montant = Integer.parseInt(readLineSafe());
                    new Deposit().deposit(iban, montant);
                    break;
                case "2":
                    System.out.print("IBAN eingeben: ");
                    String iban2 = readLineSafe();
                    new Balance().checksolde(iban2);
                    break;
                case "3":
                    System.out.print("IBAN eingeben: ");
                    String iban3 = readLineSafe();
                    System.out.print("PIN-Code eingeben: ");
                    String pincode = readLineSafe();
                    System.out.print("Betrag für die Auszahlung eingeben (in €): ");
                    int auszahlung = Integer.parseInt(readLineSafe());
                    Withdrawal withdrawal = new Withdrawal();
                    boolean reponse = withdrawal.retrait(iban3, pincode, auszahlung);
                    if (reponse) {
                        System.out.println("Auszahlung erfolgreich durchgeführt!");
                    } else {
                        System.out.println("Auszahlung fehlgeschlagen!");
                    }
                    break;
                default:
                    System.out.println("Ungültige Option.");
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Eingabefehler: " + e.getMessage());
        }
    }
}
