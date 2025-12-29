package ru.netology.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ru.netology.model.User;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AuthService {

    @Autowired
    private UserService userService;

    @Value("${app.token.expiration-hours:24}")
    private int tokenExpirationHours;

    public String authenticate(String login, String password) {
        User user = userService.findByLogin(login)
                .filter(u -> u.getPassword().equals(password))
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));

        String token = UUID.randomUUID().toString();
        user.setAuthToken(token);
        user.setTokenExpiry(LocalDateTime.now().plusHours(tokenExpirationHours));
        userService.save(user);

        return token;
    }

    public void logout(String authToken) {
        userService.findByToken(authToken).ifPresent(user -> {
            user.setAuthToken(null);
            user.setTokenExpiry(null);
            userService.save(user);
        });
    }

    public User getUserByToken(String authToken) {
        return userService.findByToken(authToken)
                .filter(user -> user.getTokenExpiry().isAfter(LocalDateTime.now()))
                .orElseThrow(() -> new RuntimeException("Unauthorized"));
    }
}
