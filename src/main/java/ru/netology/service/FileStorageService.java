package ru.netology.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ru.netology.model.FileInfo;
import ru.netology.model.User;
import ru.netology.repository.FileRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

@Service
public class FileStorageService {

    @Value("${app.storage.path}")
    private String storagePath;

    @Autowired
    private FileRepository fileRepository;

    private Path getStoragePath() throws IOException {
        Path path = Paths.get(storagePath);
        if (!Files.exists(path)) {
            Files.createDirectories(path);
        }
        return path;
    }

    private Path getUserFilePath(User user, String filename) throws IOException {
        Path userDir = getStoragePath().resolve(user.getLogin());
        if (!Files.exists(userDir)) {
            Files.createDirectories(userDir);
        }
        return userDir.resolve(filename);
    }

    public void storeFile(User user, String filename, MultipartFile file) throws IOException {
        Path filePath = getUserFilePath(user, filename);
        Files.write(filePath, file.getBytes());

        FileInfo fileInfo = new FileInfo(filename, file.getSize(), user);
        fileRepository.save(fileInfo);
    }

    public byte[] loadFile(User user, String filename) throws IOException {
        Path filePath = getUserFilePath(user, filename);
        return Files.readAllBytes(filePath);
    }

    public void deleteFile(User user, String filename) throws IOException {
        Path filePath = getUserFilePath(user, filename);
        Files.deleteIfExists(filePath);
        fileRepository.deleteByUserAndFilename(user, filename);
    }

    public void renameFile(User user, String filename, String newName) throws IOException {
        Path oldPath = getUserFilePath(user, filename);
        Path newPath = getUserFilePath(user, newName);
        Files.move(oldPath, newPath, StandardCopyOption.REPLACE_EXISTING);

        FileInfo fileInfo = fileRepository.findByUserAndFilename(user, filename)
                .orElseThrow(() -> new RuntimeException("File not found"));
        fileInfo.setFilename(newName);
        fileRepository.save(fileInfo);
    }

    public List<FileInfo> listFiles(User user, int limit) {
        List<FileInfo> files = fileRepository.findByUser(user);
        return files.stream().limit(limit > 0 ? limit : files.size()).toList();
    }
}
