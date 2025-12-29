package ru.netology.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.netology.model.AuthRequest;
import ru.netology.service.AuthService;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthService authService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void login_Successful_ReturnsToken() throws Exception {

        AuthRequest authRequest = new AuthRequest("testuser", "testpassword");
        String expectedToken = "test-token-123";

        when(authService.authenticate("testuser", "testpassword"))
                .thenReturn(expectedToken);


        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(authRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.auth-token").value(expectedToken));

        verify(authService).authenticate("testuser", "testpassword");
    }

    @Test
    void login_InvalidCredentials_ReturnsBadRequest() throws Exception {

        AuthRequest authRequest = new AuthRequest("wronguser", "wrongpassword");

        when(authService.authenticate(anyString(), anyString()))
                .thenThrow(new RuntimeException("Invalid credentials"));


        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(authRequest)))
                .andExpect(status().is4xxClientError());
    }

    @Test
    void logout_ValidToken_ReturnsOk() throws Exception {

        String authToken = "valid-token";


        mockMvc.perform(post("/logout")
                        .header("auth-token", authToken))
                .andExpect(status().isOk());

        verify(authService).logout(authToken);
    }

    @Test
    void logout_NoToken_ReturnsUnauthorized() throws Exception {

        mockMvc.perform(post("/logout"))
                .andExpect(status().is4xxClientError());
    }
}
