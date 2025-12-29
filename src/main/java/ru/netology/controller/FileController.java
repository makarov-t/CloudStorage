package ru.netology.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.netology.model.FileInfo;
import ru.netology.model.User;
import ru.netology.service.AuthService;
import ru.netology.service.FileStorageService;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
public class FileController {

    @Autowired
    private AuthService authService;

    @Autowired
    private FileStorageService fileStorageService;

    @PostMapping("/file")
    public ResponseEntity<Void> uploadFile(
            @RequestHeader("auth-token") String authToken,
            @RequestParam("filename") String filename,
            @RequestBody MultipartFile file) throws IOException {

        User user = authService.getUserByToken(authToken);
        fileStorageService.storeFile(user, filename, file);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/file")
    public ResponseEntity<Void> deleteFile(
            @RequestHeader("auth-token") String authToken,
            @RequestParam("filename") String filename) throws IOException {

        User user = authService.getUserByToken(authToken);
        fileStorageService.deleteFile(user, filename);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/file")
    public ResponseEntity<byte[]> downloadFile(
            @RequestHeader("auth-token") String authToken,
            @RequestParam("filename") String filename) throws IOException {

        User user = authService.getUserByToken(authToken);
        byte[] fileContent = fileStorageService.loadFile(user, filename);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .body(fileContent);
    }

    @PutMapping("/file")
    public ResponseEntity<Void> renameFile(
            @RequestHeader("auth-token") String authToken,
            @RequestParam("filename") String filename,
            @RequestBody Map<String, String> request) throws IOException {

        User user = authService.getUserByToken(authToken);
        String newName = request.get("name");
        fileStorageService.renameFile(user, filename, newName);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/list")
    public ResponseEntity<List<FileInfo>> listFiles(
            @RequestHeader("auth-token") String authToken,
            @RequestParam(value = "limit", defaultValue = "0") int limit) {

        User user = authService.getUserByToken(authToken);
        List<FileInfo> files = fileStorageService.listFiles(user, limit);
        return ResponseEntity.ok(files);
    }
}
