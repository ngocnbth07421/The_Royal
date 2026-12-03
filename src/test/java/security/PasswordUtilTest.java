package security;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PasswordUtilTest {
    @Test void hashVerifiesOnlyCorrectPassword() {
        String encoded = PasswordUtil.hash("StrongPass!2026".toCharArray());
        assertTrue(PasswordUtil.verify("StrongPass!2026".toCharArray(), encoded));
        assertFalse(PasswordUtil.verify("WrongPass!2026".toCharArray(), encoded));
        assertFalse(PasswordUtil.verify("StrongPass!2026".toCharArray(), "invalid"));
    }
}
