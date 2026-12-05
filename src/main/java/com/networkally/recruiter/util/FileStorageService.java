package com.networkally.recruiter.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final Set<String> IMAGE_TYPES = Set.of("image/jpeg", "image/jpg", "image/png");
    private static final Set<String> DOCUMENT_TYPES = Set.of(
            "application/pdf",
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
    );
    private static final long PHOTO_LIMIT = 2L * 1024 * 1024;
    private static final long DOCUMENT_LIMIT = 10L * 1024 * 1024;
    private static final long ZIP_LIMIT = 50L * 1024 * 1024;

    @Value("${file.upload.dir:uploads}")
    private String uploadDir;

    public String storePhoto(MultipartFile file, String folder) throws IOException {
        requireFile(file, "Profile photo");
        if (file.getSize() > PHOTO_LIMIT) {
            throw new IllegalArgumentException("The profile photo must be 2MB or smaller");
        }
        String name = filename(file);
        boolean extensionOk = name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png");
        String type = contentType(file);
        boolean typeOk = IMAGE_TYPES.contains(type) || (extensionOk && (type.isBlank() || "application/octet-stream".equals(type)));
        if (!extensionOk || !typeOk) {
            throw new IllegalArgumentException("Upload a JPG or PNG photo");
        }
        return store(file, folder);
    }

    public String storeDocument(MultipartFile file, String folder) throws IOException {
        requireFile(file, "Document");
        if (file.getSize() > DOCUMENT_LIMIT) {
            throw new IllegalArgumentException("The document must be 10MB or smaller");
        }
        String name = filename(file);
        boolean extensionOk = name.endsWith(".pdf") || name.endsWith(".doc") || name.endsWith(".docx");
        String type = contentType(file);
        boolean typeOk = DOCUMENT_TYPES.contains(type) || (extensionOk && (type.isBlank() || "application/octet-stream".equals(type)));
        if (!extensionOk || !typeOk) {
            throw new IllegalArgumentException("Upload a PDF, DOC, or DOCX file");
        }
        return store(file, folder);
    }

    public String storeZip(MultipartFile file, String folder) throws IOException {
        requireFile(file, "Zip file");
        if (file.getSize() > ZIP_LIMIT) {
            throw new IllegalArgumentException("The ZIP file must be 50MB or smaller");
        }
        String name = filename(file);
        String type = contentType(file);
        boolean zip = name.endsWith(".zip")
                || "application/zip".equals(type)
                || "application/x-zip-compressed".equals(type);
        if (!zip) {
            throw new IllegalArgumentException("Upload a ZIP file");
        }
        return store(file, folder);
    }

    private void requireFile(MultipartFile file, String label) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(label + " is empty");
        }
    }

    private String store(MultipartFile file, String folder) throws IOException {
        String original = file.getOriginalFilename();
        String extension = original != null && original.contains(".")
                ? original.substring(original.lastIndexOf('.')).toLowerCase(Locale.ROOT)
                : "";
        String storedName = UUID.randomUUID() + extension;
        Path directory = Paths.get(uploadDir, folder).toAbsolutePath().normalize();
        Files.createDirectories(directory);
        Path destination = directory.resolve(storedName);
        Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);
        return folder + "/" + storedName;
    }

    private String filename(MultipartFile file) {
        return file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase(Locale.ROOT);
    }

    private String contentType(MultipartFile file) {
        return file.getContentType() == null ? "" : file.getContentType().toLowerCase(Locale.ROOT);
    }
}
