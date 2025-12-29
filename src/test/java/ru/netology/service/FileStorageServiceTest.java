package ru.netology.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.multipart.MultipartFile;
import ru.netology.model.FileInfo;
import ru.netology.model.User;
import ru.netology.repository.FileRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FileStorageServiceTest {

    @TempDir
    Path tempDir;
    @Mock
    private FileRepository fileRepository;
    @InjectMocks
    private FileStorageService fileStorageService;
    private User testUser;
    private MultipartFile testFile;

    @BeforeEach
    void setUp() {
        testUser = new User("testuser", "password");
        testUser.setId(1L);

        testFile = new MockMultipartFile(
                "file",
                "test.txt",
                "text/plain",
                "Hello, World!".getBytes()
        );


        ReflectionTestUtils.setField(fileStorageService, "storagePath", tempDir.toString());
    }

    @Test
    void storeFile_ValidFile_SavesFileAndMetadata() throws IOException {

        when(fileRepository.save(any(FileInfo.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));


        fileStorageService.storeFile(testUser, "test.txt", testFile);


        verify(fileRepository).save(any(FileInfo.class));


        Path expectedFile = tempDir.resolve("testuser").resolve("test.txt");
        assertTrue(Files.exists(expectedFile));
        assertEquals("Hello, World!", new String(Files.readAllBytes(expectedFile)));
    }

    @Test
    void storeFile_IOException_ThrowsException() throws IOException {

        MultipartFile corruptFile = mock(MultipartFile.class);
        when(corruptFile.getBytes()).thenThrow(new IOException("File error"));


        assertThrows(IOException.class, () ->
                fileStorageService.storeFile(testUser, "corrupt.txt", corruptFile));
    }

    @Test
    void loadFile_ExistingFile_ReturnsFileContent() throws IOException {

        Path userDir = tempDir.resolve("testuser");
        Files.createDirectories(userDir);
        Path testFilePath = userDir.resolve("test.txt");
        Files.write(testFilePath, "File content".getBytes());


        byte[] content = fileStorageService.loadFile(testUser, "test.txt");


        assertArrayEquals("File content".getBytes(), content);
    }

    @Test
    void loadFile_NonExistentFile_ThrowsException() {

        assertThrows(IOException.class, () ->
                fileStorageService.loadFile(testUser, "nonexistent.txt"));
    }

    @Test
    void deleteFile_ExistingFile_DeletesFileAndMetadata() throws IOException {

        Path userDir = tempDir.resolve("testuser");
        Files.createDirectories(userDir);
        Path testFilePath = userDir.resolve("test.txt");
        Files.write(testFilePath, "Content".getBytes());

        doNothing().when(fileRepository).deleteByUserAndFilename(testUser, "test.txt");

        fileStorageService.deleteFile(testUser, "test.txt");


        verify(fileRepository).deleteByUserAndFilename(testUser, "test.txt");
        assertFalse(Files.exists(testFilePath));
    }

    @Test
    void deleteFile_NonExistentFile_ThrowsException() {

        doNothing().when(fileRepository).deleteByUserAndFilename(testUser, "nonexistent.txt");


        assertThrows(IOException.class, () ->
                fileStorageService.deleteFile(testUser, "nonexistent.txt"));
    }

    @Test
    void renameFile_ExistingFile_RenamesFileAndUpdatesMetadata() throws IOException {

        Path userDir = tempDir.resolve("testuser");
        Files.createDirectories(userDir);
        Path oldFilePath = userDir.resolve("oldname.txt");
        Files.write(oldFilePath, "Content".getBytes());

        FileInfo oldFileInfo = new FileInfo("oldname.txt", 7L, testUser);
        FileInfo newFileInfo = new FileInfo("newname.txt", 7L, testUser);

        when(fileRepository.findByUserAndFilename(testUser, "oldname.txt"))
                .thenReturn(Optional.of(oldFileInfo));
        when(fileRepository.save(any(FileInfo.class)))
                .thenReturn(newFileInfo);


        fileStorageService.renameFile(testUser, "oldname.txt", "newname.txt");


        verify(fileRepository).save(oldFileInfo);
        assertEquals("newname.txt", oldFileInfo.getFilename());

        Path newFilePath = userDir.resolve("newname.txt");
        assertTrue(Files.exists(newFilePath));
        assertFalse(Files.exists(oldFilePath));
    }

    @Test
    void renameFile_NonExistentFile_ThrowsException() {

        when(fileRepository.findByUserAndFilename(testUser, "nonexistent.txt"))
                .thenReturn(Optional.empty());


        assertThrows(RuntimeException.class, () ->
                fileStorageService.renameFile(testUser, "nonexistent.txt", "newname.txt"));
    }

    @Test
    void listFiles_UserHasFiles_ReturnsFileList() {

        List<FileInfo> expectedFiles = List.of(
                new FileInfo("file1.txt", 100L, testUser),
                new FileInfo("file2.txt", 200L, testUser)
        );

        when(fileRepository.findByUser(testUser)).thenReturn(expectedFiles);


        List<FileInfo> result = fileStorageService.listFiles(testUser, 10);


        assertEquals(2, result.size());
        assertEquals("file1.txt", result.get(0).getFilename());
        assertEquals("file2.txt", result.get(1).getFilename());
    }

    @Test
    void listFiles_WithLimit_ReturnsLimitedList() {

        List<FileInfo> allFiles = List.of(
                new FileInfo("file1.txt", 100L, testUser),
                new FileInfo("file2.txt", 200L, testUser),
                new FileInfo("file3.txt", 300L, testUser)
        );

        when(fileRepository.findByUser(testUser)).thenReturn(allFiles);


        List<FileInfo> result = fileStorageService.listFiles(testUser, 2);


        assertEquals(2, result.size());
    }

    @Test
    void listFiles_NoFiles_ReturnsEmptyList() {

        when(fileRepository.findByUser(testUser)).thenReturn(List.of());


        List<FileInfo> result = fileStorageService.listFiles(testUser, 10);


        assertTrue(result.isEmpty());
    }
}
