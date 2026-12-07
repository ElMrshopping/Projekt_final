package org.example.AppResources;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mindrot.jbcrypt.BCrypt;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VerificationTest {

    @Mock
    Connection connection;
    @Mock
    PreparedStatement preparedStatement;
    @Mock
    ResultSet resultSet;

    Verification verification;

    @BeforeEach
    void setUp() {
        verification = new Verification(connection);
    }

    @Test
    void verifyIban_whenExists_returnsTrue() throws SQLException {
        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true);

        boolean result = verification.verifyIban("DE32747874344318304637");
        assertTrue(result);
    }

    @Test
    void verifyIban_whenNotFound_returnsFalse() throws SQLException {
        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(false);

        boolean response = verification.verifyIban("INVALID_IBAN");
        assertFalse(response);
    }

    @Test
    void verifyEmailExiste_whenExists_returnsTrue() throws SQLException {
        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true);

        assertTrue(verification.verifyEmailExiste("kunde@example.com"));
    }

    @Test
    void verifyPinWithiban_whenPinMatchesBcryptHash_returnsTrue() throws SQLException {
        String hashedPin = BCrypt.hashpw("456789", BCrypt.gensalt());
        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true);
        when(resultSet.getString("pin_client")).thenReturn(hashedPin);

        boolean result = verification.verifyPinWithiban("DE32747874344318304637", "456789");
        assertTrue(result);
    }

    @Test
    void verifyPinWithiban_whenPinDoesNotMatch_returnsFalse() throws SQLException {
        String hashedPin = BCrypt.hashpw("456789", BCrypt.gensalt());
        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true);
        when(resultSet.getString("pin_client")).thenReturn(hashedPin);

        boolean response = verification.verifyPinWithiban("DE32747874344318304637", "000000");
        assertFalse(response);
    }

    @Test
    void verifyPinWithiban_whenIbanNotFound_returnsFalse() throws SQLException {
        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(false);

        boolean response = verification.verifyPinWithiban("DE00000000000000000000", "456789");
        assertFalse(response);
    }

    @Test
    void verifySoldo_whenBalanceSufficient_returnsTrue() throws SQLException {
        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true);
        when(resultSet.getInt(1)).thenReturn(1000);

        assertTrue(verification.verifySoldo(500, "DE32747874344318304637"));
    }

    @Test
    void verifySoldo_whenBalanceInsufficient_returnsFalse() throws SQLException {
        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true);
        when(resultSet.getInt(1)).thenReturn(200);

        assertFalse(verification.verifySoldo(500, "DE32747874344318304637"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"+4915123456789", "01512345678", "491701234567890"})
    void verifyTelefon_validNumbers_returnsTrue(String phone) {
        assertTrue(verification.verifyTelefon(phone));
    }

    @ParameterizedTest
    @ValueSource(strings = {"12345", "abc12345678", "+49 151 2345", ""})
    void verifyTelefon_invalidNumbers_returnsFalse(String phone) {
        assertFalse(verification.verifyTelefon(phone));
    }
}
