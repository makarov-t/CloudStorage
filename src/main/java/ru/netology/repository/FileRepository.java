package ru.netology.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.netology.model.FileInfo;
import ru.netology.model.User;

import java.util.List;
import java.util.Optional;

@Repository
public interface FileRepository extends JpaRepository<FileInfo, Long> {
    List<FileInfo> findByUser(User user);

    Optional<FileInfo> findByUserAndFilename(User user, String filename);

    void deleteByUserAndFilename(User user, String filename);
}
