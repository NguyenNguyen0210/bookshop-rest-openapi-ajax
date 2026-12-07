package com.hcmute.webshop.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import org.apache.commons.io.FilenameUtils;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.hcmute.webshop.config.MediaProperties;
import com.hcmute.webshop.exception.MediaStorageException;

@Service
public class MediaStorageService {

    private final Path uploadRoot;

    public MediaStorageService(MediaProperties properties) {
        this.uploadRoot = Paths.get(properties.getUploadDir()).toAbsolutePath().normalize();
    }

    public void prepareDirectory() {
        try {
            Files.createDirectories(uploadRoot);
        } catch (IOException ex) {
            throw new MediaStorageException("Không thể khởi tạo thư mục lưu trữ file", ex);
        }
    }

    public String saveFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        String ext = FilenameUtils.getExtension(file.getOriginalFilename());
        String generatedName = "media_" + UUID.randomUUID().toString().replace("-", "")
                + (ext != null && !ext.isBlank() ? "." + ext.toLowerCase() : "");

        Path targetPath = uploadRoot.resolve(generatedName).normalize();
        if (!targetPath.getParent().equals(uploadRoot)) {
            throw new MediaStorageException("Tên file không hợp lệ");
        }

        try {
            Files.createDirectories(uploadRoot);
            try (InputStream stream = file.getInputStream()) {
                Files.copy(stream, targetPath, StandardCopyOption.REPLACE_EXISTING);
            }
            return generatedName;
        } catch (IOException ex) {
            throw new MediaStorageException("Lưu file thất bại: " + generatedName, ex);
        }
    }

    public Resource readAsResource(String filename) {
        try {
            Path filePath = uploadRoot.resolve(filename).normalize();
            if (!filePath.startsWith(uploadRoot)) {
                throw new MediaStorageException("Truy cập file không được phép");
            }
            Resource resource = new UrlResource(filePath.toUri());
            if (resource.exists() && resource.isReadable()) {
                return resource;
            }
            throw new MediaStorageException("Không tìm thấy file: " + filename);
        } catch (Exception ex) {
            throw new MediaStorageException("Không thể đọc file: " + filename, ex);
        }
    }
}
