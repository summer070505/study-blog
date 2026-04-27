package com.xuyiming.study_blog.controller;

import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import java.io.InputStream;

@RestController
@RequestMapping("/api/files")
public class MinioFileController {

    @Autowired
    private MinioClient minioClient;

    @Value("${minio.bucket-name}")
    private String bucketName;

    @Value("${app.resource.base-url}")   // 注入自定义配置
    private String baseUrl;

    @GetMapping("/{filename:.+}")
    public void downloadFile(@PathVariable String filename, HttpServletResponse response) throws Exception {
        downloadFromMinio(filename, response);
    }


    // 兼容旧路径（如果需要）
    @GetMapping("/files/{filename:.+}")
    public void downloadFileWithPath(@PathVariable String filename, HttpServletResponse response) throws Exception {
        downloadFromMinio(filename, response);
    }

    private void downloadFromMinio(String filename, HttpServletResponse response) throws Exception {
        // 从 MinIO 获取文件流
        try (InputStream stream = minioClient.getObject(
                GetObjectArgs.builder()
                        .bucket(bucketName)
                        .object(filename)
                        .build())) {

            // 关键修复：根据文件扩展名设置正确的 Content-Type
            String contentType = getContentType(filename);
            response.setContentType(contentType);

            // 设置缓存头（可选）
            response.setHeader("Cache-Control", "max-age=3600");

            // 写入响应流
            ServletOutputStream outputStream = response.getOutputStream();
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = stream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            outputStream.flush();
        }
    }

    private String getContentType(String filename) {
        String lower = filename.toLowerCase();
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) {
            return "image/jpeg";
        } else if (lower.endsWith(".png")) {
            return "image/png";
        } else if (lower.endsWith(".gif")) {
            return "image/gif";
        } else if (lower.endsWith(".webp")) {
            return "image/webp";
        } else if (lower.endsWith(".pdf")) {
            return "application/pdf";
        } else {
            return "application/octet-stream";
        }
    }
}