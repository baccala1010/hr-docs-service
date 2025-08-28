package com.example.hrds.security;

import com.example.hrds.config.JwtProperties;
import com.example.hrds.domain.entity.Role;
import com.example.hrds.domain.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class JwtTokenProviderTest {

    private JwtTokenProvider jwtTokenProvider;
    private JwtProperties jwtProperties;
    private Authentication authentication;

    @BeforeEach
    void setUp() {
        jwtProperties = new JwtProperties();
        jwtProperties.setSecret("myTestSecretKey12345678901234567890123456789012345");
        jwtProperties.setExpiration(3600000L);
        jwtProperties.setRefreshExpiration(86400000L);

        jwtTokenProvider = new JwtTokenProvider(jwtProperties);

        User testUser = new User();
        testUser.setId(UUID.randomUUID());
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");

        Role adminRole = new Role();
        adminRole.setName("ADMIN");
        testUser.setRoles(Set.of(adminRole));

        UserPrincipal userPrincipal = UserPrincipal.create(testUser);
        authentication = new UsernamePasswordAuthenticationToken(
            userPrincipal,
            null,
            List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
        );
    }

    @Test
    void shouldGenerateValidAccessToken() {
        String token = jwtTokenProvider.generateToken(authentication);

        assertThat(token).isNotNull();
        assertThat(token).isNotEmpty();
        assertTrue(jwtTokenProvider.validateToken(token));

        String tokenType = jwtTokenProvider.getTokenTypeFromToken(token);
        assertThat(tokenType).isNull();
    }

    @Test
    void shouldGenerateValidRefreshToken() {
        String refreshToken = jwtTokenProvider.generateRefreshToken(authentication);

        assertThat(refreshToken).isNotNull();
        assertThat(refreshToken).isNotEmpty();
        assertTrue(jwtTokenProvider.validateToken(refreshToken));
        assertTrue(jwtTokenProvider.validateRefreshToken(refreshToken));

        String tokenType = jwtTokenProvider.getTokenTypeFromToken(refreshToken);
        assertThat(tokenType).isEqualTo("refresh");
    }

    @Test
    void shouldExtractUsernameFromToken() {
        String token = jwtTokenProvider.generateToken(authentication);

        String extractedUsername = jwtTokenProvider.getUsernameFromToken(token);

        assertThat(extractedUsername).isEqualTo("testuser");
    }

    @Test
    void shouldExtractUserIdFromToken() {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        String token = jwtTokenProvider.generateToken(authentication);

        String extractedUserId = jwtTokenProvider.getUserIdFromToken(token);

        assertThat(extractedUserId).isEqualTo(userPrincipal.getId().toString());
    }

    @Test
    void shouldValidateAccessTokenButNotAsRefreshToken() {
        String accessToken = jwtTokenProvider.generateToken(authentication);

        assertTrue(jwtTokenProvider.validateToken(accessToken));
        assertFalse(jwtTokenProvider.validateRefreshToken(accessToken));
    }

    @Test
    void shouldValidateRefreshTokenProperly() {
        String refreshToken = jwtTokenProvider.generateRefreshToken(authentication);

        assertTrue(jwtTokenProvider.validateToken(refreshToken));
        assertTrue(jwtTokenProvider.validateRefreshToken(refreshToken));
    }

    @Test
    void shouldRejectInvalidTokens() {
        String invalidToken = "invalid.token.here";

        assertFalse(jwtTokenProvider.validateToken(invalidToken));
        assertFalse(jwtTokenProvider.validateRefreshToken(invalidToken));
    }

    @Test
    void shouldRejectNullOrEmptyTokens() {
        assertFalse(jwtTokenProvider.validateToken(null));
        assertFalse(jwtTokenProvider.validateToken(""));
        assertFalse(jwtTokenProvider.validateRefreshToken(null));
        assertFalse(jwtTokenProvider.validateRefreshToken(""));
    }

    @Test
    void shouldGenerateDifferentTokensForSameUser() {
        String token1 = jwtTokenProvider.generateToken(authentication);

        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        String token2 = jwtTokenProvider.generateToken(authentication);

        assertThat(token1).isNotEqualTo(token2);
        assertTrue(jwtTokenProvider.validateToken(token1));
        assertTrue(jwtTokenProvider.validateToken(token2));
    }

    @Test
    void shouldGenerateTokensWithCorrectClaims() {
        String token = jwtTokenProvider.generateToken(authentication);

        String username = jwtTokenProvider.getUsernameFromToken(token);
        String userId = jwtTokenProvider.getUserIdFromToken(token);

        assertThat(username).isEqualTo("testuser");
        assertThat(userId).isNotNull();
        assertThat(UUID.fromString(userId)).isNotNull();
    }

    @Test
    void shouldHandleTokenValidationErrors() {
        String[] invalidTokens = {
            "not.a.token",
            "too.few.parts",
            "",
            "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.invalid.signature"
        };

        for (String invalidToken : invalidTokens) {
            assertFalse(jwtTokenProvider.validateToken(invalidToken),
                "Token should be invalid: " + invalidToken);
            assertFalse(jwtTokenProvider.validateRefreshToken(invalidToken),
                "Refresh token validation should fail: " + invalidToken);
        }
    }
}
