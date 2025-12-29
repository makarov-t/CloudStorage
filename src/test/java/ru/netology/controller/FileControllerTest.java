package ru.netology.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import ru.netology.model.User;
import ru.netology.service.AuthService;
import ru.netology.service.FileStorageService;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(FileController.class)
class FileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthService authService;

    @MockBean
    private FileStorageService fileStorageService;

    @Test
    void uploadFile_ValidRequest_ReturnsOk() throws Exception {
        User user = new User("test", "password");
        when(authService.getUserByToken("valid-token")).thenReturn(user);

        MockMultipartFile file = new MockMultipartFile(
                "file", "test.txt", "text/plain", "content".getBytes());

        mockMvc.perform(multipart("/file")
                        .file(file)
                        .param("filename", "test.txt")
                        .header("auth-token", "valid-token"))
                .andExpect(status().isOk());
    }

    @Test
    void uploadFile_InvalidToken_ReturnsUnauthorized() throws Exception {
        when(authService.getUserByToken("invalid-token"))
                .thenThrow(new RuntimeException("Unauthorized"));

        mockMvc.perform(post("/file")
                        .param("filename", "test.txt")
                        .header("auth-token", "invalid-token"))
                .andExpect(status().is4xxClientError());
    }
}
