package com.zestindia.productapi.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.*;

@DisplayName("JwtUtils Unit Tests")
class JwtUtilsTest {

    private JwtUtils jwtUtils;

    private static final String SECRET =
            "ZestIndiaSecretKeyForJWTTokenGenerationMustBe256BitsLongAtLeast!!";
    private static final long EXPIRATION = 900000L; // 15 minutes

    @BeforeEach
    void setUp() {
        jwtUtils = new JwtUtils();
        ReflectionTestUtils.setField(jwtUtils, "jwtSecret", SECRET);
        ReflectionTestUtils.setField(jwtUtils, "jwtExpiration", EXPIRATION);
    }

    @Test
    @DisplayName("Should generate a valid JWT token")
    void generateToken_ShouldReturnNonNullToken() {
        String token = jwtUtils.generateToken("testuser");

        assertThat(token).isNotNull();
        assertThat(token).isNotEmpty();
        assertThat(token.split("\\.")).hasSize(3); // header.payload.signature
    }

    @Test
    @DisplayName("Should extract correct username from token")
    void getUsernameFromToken_ShouldReturnCorrectUsername() {
        String token = jwtUtils.generateToken("testuser");

        String username = jwtUtils.getUsernameFromToken(token);

        assertThat(username).isEqualTo("testuser");
    }

    @Test
    @DisplayName("Should validate a valid token")
    void validateToken_WithValidToken_ShouldReturnTrue() {
        String token = jwtUtils.generateToken("testuser");

        boolean isValid = jwtUtils.validateToken(token);

        assertThat(isValid).isTrue();
    }

    @Test
    @DisplayName("Should invalidate a tampered token")
    void validateToken_WithTamperedToken_ShouldReturnFalse() {
        String token = jwtUtils.generateToken("testuser");
        String tampered = token.substring(0, token.length() - 5) + "XXXXX";

        boolean isValid = jwtUtils.validateToken(tampered);

        assertThat(isValid).isFalse();
    }

    @Test
    @DisplayName("Should invalidate a random string")
    void validateToken_WithRandomString_ShouldReturnFalse() {
        boolean isValid = jwtUtils.validateToken("not.a.jwt");

        assertThat(isValid).isFalse();
    }

    @Test
    @DisplayName("Should invalidate empty string")
    void validateToken_WithEmptyString_ShouldReturnFalse() {
        boolean isValid = jwtUtils.validateToken("");

        assertThat(isValid).isFalse();
    }

    @Test
    @DisplayName("Tokens for different users should differ")
    void generateToken_ForDifferentUsers_ShouldBeDifferent() {
        String token1 = jwtUtils.generateToken("user1");
        String token2 = jwtUtils.generateToken("user2");

        assertThat(token1).isNotEqualTo(token2);
    }
}
