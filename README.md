# ATM- & Bankingsystem (Java)

![Java CI with Maven](https://github.com/ElMrshopping/Projekt_final/actions/workflows/maven.yml/badge.svg)

Eine modulare Java-Konsolenanwendung zur Simulation eines Geldautomaten- und Bankingsystems mit SQLite-Datenbankanbindung, sicherer PIN-Speicherung (BCrypt), automatischer deutscher IBAN-Generierung (ISO 7064 / Modulo-97), PDF-Belegerstellung (iText 7) und automatisierten Unit-Tests (JUnit 5 & Mockito).

## Funktionen

- **Kundenregistrierung:** Validierung der Eingaben (inkl. Telefonnummer per Regex) und Duplikatsprüfung per E-Mail.
- **Kontoeröffnung & IBAN-Generierung:** Automatische Generierung gültiger 22-stelliger deutscher IBANs nach dem Modulo-97-Prüfziffernverfahren (ISO 7064).
- **Sicherheit:** Gesalztes PIN-Hashing mit **jBCrypt** sowie parametrisierte SQL-Abfragen (`PreparedStatement`) gegen SQL-Injection.
- **Einzahlung, Auszahlung & Kontostandabfrage:** Überprüfung von IBAN, PIN und verfügbarem Kontostand vor jeder Transaktion.
- **PDF-Transaktionsbelege:** Automatische Erstellung formatierter A6-Quittungen im Verzeichnis `receipts/` mit **iText 7**.
- **Tests & CI:** Isolierte Unit-Tests (inkl. parametrisierter Tests) mit **JUnit 5** & **Mockito** sowie automatisierter Build über **GitHub Actions**.

## Tech Stack

- **Java 21** & **Maven**
- **SQLite** (JDBC)
- **jBCrypt** (PIN-Hashing)
- **iText 7** (PDF-Generierung)
- **JUnit 5** & **Mockito** (Unit-Testing)
- **GitHub Actions** (Continuous Integration)

## Projektstruktur

```text
src/
├── main/
│   ├── java/org/example/
│   │   ├── ATM.java                  # Einstiegspunkt & Ablaufsteuerung
│   │   ├── Client.java               # Kundenmodell
│   │   ├── AppResources/             # IBAN-Generator, PDF-Belege, Verifikation, CLI-I/O
│   │   ├── Clients/                  # Registrierung, Kontoeröffnung, Ein-/Auszahlung, Kontostand
│   │   └── Database/                 # Singleton-DB-Manager & Schema-Initialisierung
│   └── resources/
│       └── db.properties.example     # Vorlage für die Datenbankkonfiguration
└── test/
    └── java/org/example/             # JUnit 5 & Mockito Unit-Tests
```

## Lokales Setup & Ausführung

1. **Repository klonen:**
   ```bash
   git clone https://github.com/ElMrshopping/Projekt_final.git
   cd Projekt_final
   ```

2. **Datenbankkonfiguration anlegen:**
   ```bash
   cp src/main/resources/db.properties.example src/main/resources/db.properties
   ```

3. **Projekt bauen & Tests ausführen:**
   ```bash
   mvn clean test
   mvn package
   ```

4. **Anwendung starten:**
   Starte `org.example.ATM` in deiner IDE (z. B. IntelliJ IDEA) oder über Maven. Die SQLite-Tabellen werden beim Start automatisch initialisiert.
