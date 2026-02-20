package com.zestindia.productapi.service;

import com.zestindia.productapi.entity.RefreshToken;
import com.zestindia.productapi.entity.User;
import com.zestindia.productapi.exception.TokenRefreshException;
import com.zestindia.productapi.repository.RefreshTokenRepository;
import com.zestindia.productapi.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("RefreshTokenService Unit Tests")
class RefreshTokenServiceTest {

    @Mock private RefreshTokenRepository refreshTokenRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks
    private RefreshTokenService refreshTokenService;

    private User user;
    private RefreshToken validToken;
    private RefreshToken expiredToken;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(refreshTokenService, "refreshTokenDurationMs", 604800000L);

        user = User.builder()
                .id(1).username("testuser")
                .password("encoded").role("ROLE_USER")
                .build();

        validToken = RefreshToken.builder()
                .id(1).user(user)
                .token("valid-refresh-token")
                .expiryDate(Instant.now().plusSeconds(86400))
                .build();

        expiredToken = RefreshToken.builder()
                .id(2).user(user)
                .token("expired-refresh-token")
                .expiryDate(Instant.now().minusSeconds(3600))
                .build();
    }

    @Test
    @DisplayName("Should find token by token string")
    void findByToken_ShouldReturnToken() {
        when(refreshTokenRepository.findByToken("valid-refresh-token"))
                .thenReturn(Optional.of(validToken));

        Optional<RefreshToken> result = refreshTokenService.findByToken("valid-refresh-token");

        assertThat(result).isPresent();
        assertThat(result.get().getToken()).isEqualTo("valid-refresh-token");
    }

    @Test
    @DisplayName("Should return empty when token not found")
    void findByToken_WhenNotFound_ShouldReturnEmpty() {
        when(refreshTokenRepository.findByToken("nonexistent")).thenReturn(Optional.empty());

        Optional<RefreshToken> result = refreshTokenService.findByToken("nonexistent");

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Should create refresh token and delete old one")
    void createRefreshToken_ShouldDeleteOldAndCreateNew() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(refreshTokenRepository.deleteByUser(user)).thenReturn(1);
        when(refreshTokenRepository.save(any(RefreshToken.class))).thenReturn(validToken);

        RefreshToken result = refreshTokenService.createRefreshToken("testuser");

        assertThat(result).isNotNull();
        assertThat(result.getUser().getUsername()).isEqualTo("testuser");
        verify(refreshTokenRepository).deleteByUser(user);
        verify(refreshTokenRepository).save(any(RefreshToken.class));
    }

    @Test
    @DisplayName("Should return token when not expired")
    void verifyExpiration_WhenNotExpired_ShouldReturnToken() {
        RefreshToken result = refreshTokenService.verifyExpiration(validToken);

        assertThat(result).isEqualTo(validToken);
        verify(refreshTokenRepository, never()).delete(any());
    }

    @Test
    @DisplayName("Should throw exception and delete when token is expired")
    void verifyExpiration_WhenExpired_ShouldThrowAndDelete() {
        assertThatThrownBy(() -> refreshTokenService.verifyExpiration(expiredToken))
                .isInstanceOf(TokenRefreshException.class)
                .hasMessageContaining("expired");

        verify(refreshTokenRepository).delete(expiredToken);
    }
}
