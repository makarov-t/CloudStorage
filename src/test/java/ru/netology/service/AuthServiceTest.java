package ru.netology.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.netology.model.User;
import ru.netology.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AuthService authService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User("testuser", "testpassword");
        testUser.setId(1L);
    }

    @Test
    void authenticate_ValidCredentials_ReturnsToken() {

        when(userRepository.findByLogin("testuser"))
                .thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class)))
                .thenReturn(testUser);


        String token = authService.authenticate("testuser", "testpassword");


        assertNotNull(token);
        assertTrue(token.length() > 0);
        verify(userRepository).save(testUser);
        assertNotNull(testUser.getAuthToken());
        assertNotNull(testUser.getTokenExpiry());
        assertTrue(testUser.getTokenExpiry().isAfter(LocalDateTime.now()));
    }

    @Test
    void authenticate_UserNotFound_ThrowsException() {

        when(userRepository.findByLogin("unknownuser"))
                .thenReturn(Optional.empty());


        assertThrows(RuntimeException.class, () ->
                authService.authenticate("unknownuser", "password"));
    }

    @Test
    void authenticate_WrongPassword_ThrowsException() {

        when(userRepository.findByLogin("testuser"))
                .thenReturn(Optional.of(testUser));

        // Act & Assert
        assertThrows(RuntimeException.class, () ->
                authService.authenticate("testuser", "wrongpassword"));
    }

    @Test
    void logout_ValidToken_ClearsToken() {

        testUser.setAuthToken("existing-token");
        testUser.setTokenExpiry(LocalDateTime.now().plusHours(1));

        when(userRepository.findByAuthToken("existing-token"))
                .thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class)))
                .thenReturn(testUser);


        authService.logout("existing-token");


        verify(userRepository).save(testUser);
        assertNull(testUser.getAuthToken());
        assertNull(testUser.getTokenExpiry());
    }

    @Test
    void logout_TokenNotFound_DoesNothing() {

        when(userRepository.findByAuthToken("nonexistent-token"))
                .thenReturn(Optional.empty());


        authService.logout("nonexistent-token");


        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void getUserByToken_ValidToken_ReturnsUser() {

        testUser.setAuthToken("valid-token");
        testUser.setTokenExpiry(LocalDateTime.now().plusHours(1));

        when(userRepository.findByAuthToken("valid-token"))
                .thenReturn(Optional.of(testUser));


        User result = authService.getUserByToken("valid-token");


        assertNotNull(result);
        assertEquals(testUser, result);
    }

    @Test
    void getUserByToken_ExpiredToken_ThrowsException() {

        testUser.setAuthToken("expired-token");
        testUser.setTokenExpiry(LocalDateTime.now().minusHours(1));

        when(userRepository.findByAuthToken("expired-token"))
                .thenReturn(Optional.of(testUser));


        assertThrows(RuntimeException.class, () ->
                authService.getUserByToken("expired-token"));
    }

    @Test
    void getUserByToken_InvalidToken_ThrowsException() {

        when(userRepository.findByAuthToken("invalid-token"))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
                authService.getUserByToken("invalid-token"));
    }
}
