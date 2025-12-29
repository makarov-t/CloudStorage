package ru.netology.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.netology.model.User;
import ru.netology.repository.UserRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void findByLogin_UserExists_ReturnsUser() {

        User user = new User("test", "password");
        when(userRepository.findByLogin("test")).thenReturn(Optional.of(user));

        // Act
        Optional<User> result = userService.findByLogin("test");

        // Assert
        assertTrue(result.isPresent());
        assertEquals("test", result.get().getLogin());
    }

    @Test
    void findByLogin_UserNotExists_ReturnsEmpty() {

        when(userRepository.findByLogin("test")).thenReturn(Optional.empty());


        Optional<User> result = userService.findByLogin("test");


        assertFalse(result.isPresent());
    }

    @Test
    void findByToken_ValidToken_ReturnsUser() {

        User user = new User("test", "password");
        user.setAuthToken("valid-token");
        when(userRepository.findByAuthToken("valid-token")).thenReturn(Optional.of(user));


        Optional<User> result = userService.findByToken("valid-token");


        assertTrue(result.isPresent());
        assertEquals("valid-token", result.get().getAuthToken());
    }

    @Test
    void save_User_SavesAndReturnsUser() {

        User user = new User("test", "password");
        when(userRepository.save(user)).thenReturn(user);

        User result = userService.save(user);


        assertNotNull(result);
        verify(userRepository).save(user);
    }
}