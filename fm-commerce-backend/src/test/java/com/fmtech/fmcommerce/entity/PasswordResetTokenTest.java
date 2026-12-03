
package com.fmtech.fmcommerce.entity;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

class PasswordResetTokenTest {

    @Test
    void constructorShouldCreateEmptyToken() {

        PasswordResetToken token = new PasswordResetToken();

        assertNotNull(token);
        assertNull(token.getId());
        assertNull(token.getTokenHash());
        assertNull(token.getUser());
        assertNull(token.getExpiryDate());
        assertNull(token.getUsedAt());
    }

    @Test
    void gettersAndSettersShouldWorkCorrectly() {

        PasswordResetToken token = new PasswordResetToken();

        User user = new User();
        user.setId(1L);
        user.setEmail("fatou@example.com");

        LocalDateTime expiryDate =
                LocalDateTime.of(2026, 12, 3, 15, 30);

        LocalDateTime usedAt =
                LocalDateTime.of(2026, 12, 3, 15, 10);

        token.setId(10L);
        token.setTokenHash("a".repeat(64));
        token.setUser(user);
        token.setExpiryDate(expiryDate);
        token.setUsedAt(usedAt);

        assertEquals(10L, token.getId());
        assertEquals("a".repeat(64), token.getTokenHash());
        assertSame(user, token.getUser());
        assertEquals(expiryDate, token.getExpiryDate());
        assertEquals(usedAt, token.getUsedAt());
    }

    @Test
    void usedAtShouldBeNullForUnusedToken() {

        PasswordResetToken token = new PasswordResetToken();

        token.setUsedAt(null);

        assertNull(token.getUsedAt());
    }
}

