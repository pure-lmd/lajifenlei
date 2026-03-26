package com.campus.waste.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * 本地文件服务
 */
@Service
public class FileService {
    
    @Value("${file.upload-dir:./uploads}")
    private String uploadDir;
    
    /**
     * 上传文件到本地
     */
    public String uploadFile(MultipartFile file, String folder) throws Exception {
        // 生成唯一文件名
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String filename = UUID.randomUUID().toString() + extension;

        // 创建目录
        Path dirPath = Paths.get(uploadDir, folder);
        if (!Files.exists(dirPath)) {
            Files.createDirectories(dirPath);
        }

        // 保存文件
        Path filePath = dirPath.resolve(filename);
        Files.copy(file.getInputStream(), filePath);

        // 返回完整 URL（包含后端地址）
        return "/api/uploads/" + folder + "/" + filename;
    }
    
    /**
     * 删除文件
     */
    public void deleteFile(String fileUrl) throws IOException {
        try {
            // 从 URL 提取文件路径
            if (fileUrl.startsWith("/api/uploads/")) {
                String relativePath = fileUrl.substring("/api/uploads/".length());
                Path filePath = Paths.get(uploadDir, relativePath);
                if (Files.exists(filePath)) {
                    Files.delete(filePath);
                }
            } else if (fileUrl.startsWith("/uploads/")) {
                String relativePath = fileUrl.substring(1); // 去掉开头的 /
                Path filePath = Paths.get(uploadDir, relativePath);
                if (Files.exists(filePath)) {
                    Files.delete(filePath);
                }
            }
        } catch (Exception e) {
            // 忽略删除错误
        }
    }
}
