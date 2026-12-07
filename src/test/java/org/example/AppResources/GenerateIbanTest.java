package org.example.AppResources;

import org.junit.jupiter.api.Test;

import java.math.BigInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GenerateIbanTest {

    @Test
    void generateIban_producesValidGermanIbanAccordingToIso7064() {
        GenerateIban generator = new GenerateIban();

        for (int i = 0; i < 20; i++) {
            String iban = generator.generateIban();
            assertEquals(22, iban.length(), "Deutsche IBAN muss 22 Zeichen lang sein");
            assertTrue(iban.matches("^DE\\d{20}$"), "IBAN muss dem Muster DE + 20 Ziffern entsprechen");

            // ISO 7064 Modulo-97-Prüfung: BBAN + '1314' (DE) + Prüfziffer mod 97 == 1
            String rearranged = iban.substring(4) + "1314" + iban.substring(2, 4);
            assertEquals(BigInteger.ONE, new BigInteger(rearranged).mod(BigInteger.valueOf(97)),
                    "IBAN muss die Modulo-97-Prüfsumme bestehen: " + iban);
        }
    }
}
