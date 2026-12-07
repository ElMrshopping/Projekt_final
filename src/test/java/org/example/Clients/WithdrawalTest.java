package org.example.Clients;

import org.example.AppResources.Verification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WithdrawalTest {

    @Mock
    Connection connection;
    @Mock
    Verification verification;
    @Mock
    PreparedStatement preparedStatement;

    Withdrawal withdrawal;

    @BeforeEach
    void setUp() {
        withdrawal = new Withdrawal(connection, verification);
    }

    @Test
    void retrait_whenValidPinAndSufficientBalance_returnsTrue() throws SQLException {
        String iban = "DE32747874344318304637";
        when(verification.verifyPinWithiban(iban, "1234")).thenReturn(true);
        when(verification.verifySoldo(200, iban)).thenReturn(true);
        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);

        boolean result = withdrawal.retrait(iban, "1234", 200);
        assertTrue(result);
        verify(preparedStatement, times(1)).executeUpdate();
    }

    @Test
    void retrait_whenInvalidPin_returnsFalse() throws SQLException {
        String iban = "DE32747874344318304637";
        when(verification.verifyPinWithiban(iban, "0000")).thenReturn(false);

        boolean result = withdrawal.retrait(iban, "0000", 200);
        assertFalse(result);
        verify(connection, never()).prepareStatement(anyString());
    }

    @Test
    void retrait_whenInsufficientBalance_returnsFalse() throws SQLException {
        String iban = "DE32747874344318304637";
        when(verification.verifyPinWithiban(iban, "1234")).thenReturn(true);
        when(verification.verifySoldo(9999, iban)).thenReturn(false);

        boolean result = withdrawal.retrait(iban, "1234", 9999);
        assertFalse(result);
        verify(connection, never()).prepareStatement(anyString());
    }

    @Test
    void retrait_whenAmountNonPositive_returnsFalse() throws SQLException {
        boolean result = withdrawal.retrait("DE32747874344318304637", "1234", -50);
        assertFalse(result);
        verify(connection, never()).prepareStatement(anyString());
    }
}
