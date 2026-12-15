package com.college.stock.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.*;

@Service
public class FileStorageService {
    public String store(MultipartFile file, String folder) throws IOException {
        if (file == null || file.isEmpty())
            return null;
        Path dir = Paths.get("uploads", folder).toAbsolutePath().normalize();
        Files.createDirectories(dir);
        String name = System.currentTimeMillis() + "_" + file.getOriginalFilename();
        Files.copy(file.getInputStream(), dir.resolve(name), StandardCopyOption.REPLACE_EXISTING);
        return "uploads/" + folder + "/" + name;
    }
}