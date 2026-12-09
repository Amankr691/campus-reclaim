package com.campus.lostfound.util;

import jakarta.servlet.ServletContext;
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.UUID;

/**
 * Validates and persists optional item image uploads into webapp /uploads.
 */
public final class FileUploadUtil {
    public static final long MAX_FILE_SIZE = 2 * 1024 * 1024; // 2 MB
    private static final Map<String, String> ALLOWED_TYPES = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/webp", ".webp"
    );

    private FileUploadUtil() {}

    /**
     * Validates and saves an optional image upload. Returns null if no file was chosen.
     * Throws IllegalArgumentException for invalid type or size.
     */
    public static String saveImage(Part filePart, ServletContext context) throws IOException {
        if (filePart == null || filePart.getSize() == 0) {
            return null;
        }
        if (filePart.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("Image file must be 2 MB or smaller.");
        }
        String contentType = filePart.getContentType();
        String ext = contentType == null ? null : ALLOWED_TYPES.get(contentType.toLowerCase());
        if (ext == null) {
            throw new IllegalArgumentException("Only JPG, PNG, or WEBP images are allowed.");
        }

        String realUploadDir = context.getRealPath("/uploads");
        if (realUploadDir == null) {
            throw new IOException("Uploads directory is not writable in this servlet container.");
        }
        Path uploadDir = Path.of(realUploadDir);
        Files.createDirectories(uploadDir);

        String fileName = UUID.randomUUID() + ext;
        Path destination = uploadDir.resolve(fileName);
        try (InputStream in = filePart.getInputStream()) {
            Files.copy(in, destination, StandardCopyOption.REPLACE_EXISTING);
        }
        return "uploads/" + fileName;
    }
}
