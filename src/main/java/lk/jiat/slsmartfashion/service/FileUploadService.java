package lk.jiat.slsmartfashion.service;

import jakarta.servlet.ServletContext;
import org.glassfish.jersey.media.multipart.ContentDisposition;

import java.io.*;
import java.nio.file.*;

public class FileUploadService {
    private final String uploadBasePath;
    private final String baseUrl;

    public FileUploadService(ServletContext ctx) {
        this.uploadBasePath = ctx.getRealPath("/uploads");

        String ctxPath = ctx.getContextPath();
        this.baseUrl = ctxPath + "/uploads";
    }

    public FileItem uploadFile(String subfolder, InputStream inputStream, ContentDisposition cd) {
        try {
            String originalName = cd.getFileName();
            String ext = "";
            if (originalName != null && originalName.contains(".")) {
                ext = originalName.substring(originalName.lastIndexOf(".")).toLowerCase();
            }

            if (ext.isEmpty()) ext = ".jpg";
            String fileName = System.currentTimeMillis() + ext;

            Path dir = Paths.get(uploadBasePath, subfolder);
            Files.createDirectories(dir);
            Path filePath = dir.resolve(fileName);

            Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);

            String url = baseUrl + "/" + subfolder + "/" + fileName;
            return new FileItem(fileName, url, filePath.toString());
        } catch (IOException e) {
            throw new RuntimeException("File upload failed: " + e.getMessage(), e);
        }
    }

    public static class FileItem {
        private final String fileName;
        private final String fullUrl;
        private final String absolutePath;

        public FileItem(String fileName, String fullUrl, String absolutePath) {
            this.fileName = fileName;
            this.fullUrl = fullUrl;
            this.absolutePath = absolutePath;
        }

        public String getFileName() { return fileName; }
        public String getFullUrl() { return fullUrl; }
        public String getAbsolutePath() { return absolutePath; }
    }
}
