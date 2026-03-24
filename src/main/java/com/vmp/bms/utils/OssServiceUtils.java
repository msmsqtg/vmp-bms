package com.vmp.bms.utils;

import com.alibaba.fastjson.JSONObject;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.PutObjectRequest;
import com.aliyun.oss.model.PutObjectResult;
import com.vmp.bms.rpc.AdminService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Component
@RefreshScope
public class OssServiceUtils {
    private static Logger logger = LoggerFactory.getLogger(AdminService.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy/MM/dd");
    @Value("${aliyun.oss.endpoint}")
    private String endpoint;

    @Value("${aliyun.oss.accessKeyId}")
    private String accessKeyId;

    @Value("${aliyun.oss.accessKeySecret}")
    private String accessKeySecret;

    @Value("${aliyun.oss.bucketName}")
    private String bucketName;
    private String basePath = "";

    /**
     * Uploads a MultipartFile to Alibaba Cloud OSS.
     *
     * @param file The file to upload.
     * @return The URL of the uploaded file on OSS, or null if upload fails.
     * @throws IOException If an error occurs while reading the file.
     */
    public String uploadFile(MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            logger.warn("Received an empty file for upload.");
            return null;
        }

        String originalFilename = file.getOriginalFilename();
        String fileExtension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }

        String uniqueFilename = UUID.randomUUID().toString().replace("-", "");
        String currentDatePath = LocalDateTime.now().format(DATE_FORMATTER);
        String objectName = (basePath.trim().isEmpty() ? "" : basePath.trim() + "/") + currentDatePath + "/" + uniqueFilename + fileExtension;

        try (InputStream inputStream = file.getInputStream()) {
            // Create OSS client
            OSS ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);

            // Upload the file
            PutObjectRequest putObjectRequest = new PutObjectRequest(bucketName, objectName, inputStream);
            PutObjectResult result = ossClient.putObject(putObjectRequest);

            if (result != null) {
                String fileUrl = "https://" + bucketName + "." + endpoint.replaceFirst("https://", "") + "/" + objectName;
                logger.info("File uploaded successfully to: {}", fileUrl);
                return fileUrl;
            } else {
                logger.error("Failed to upload file: {}", originalFilename);
                return null;
            }

        } catch (Exception e) {
            logger.error("Error during OSS upload of file: {}", originalFilename, e);
            return null;
        } finally {
            // Shutdown OSS client
            try {
                OSS ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);
                ossClient.shutdown();
            } catch (Exception e) {
                logger.error("Error shutting down OSS client.", e);
            }
        }
    }

    /**
     * Uploads an InputStream to Alibaba Cloud OSS.
     *
     * @param inputStream The InputStream to upload.
     * @param filename    The original filename (optional, for generating object key).
     * @return The URL of the uploaded file on OSS, or null if upload fails.
     */
    public JSONObject uploadFile(InputStream inputStream, String filename) {
        JSONObject obj = new JSONObject();
        if (inputStream == null) {
            logger.warn("Received a null InputStream for upload.");
            return null;
        }

        String fileExtension = "";
        if (filename != null && filename.contains(".")) {
            fileExtension = filename.substring(filename.lastIndexOf("."));
        }

        String uniqueFilename = UUID.randomUUID().toString().replace("-", "");
        String currentDatePath = LocalDateTime.now().format(DATE_FORMATTER);
        String objectName = (basePath.trim().isEmpty() ? "" : basePath.trim() + "/") + currentDatePath + "/" + uniqueFilename + fileExtension;

        try {
            // Create OSS client
            OSS ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);

            // Upload the stream
            PutObjectRequest putObjectRequest = new PutObjectRequest(bucketName, objectName, inputStream);
            PutObjectResult result = ossClient.putObject(putObjectRequest);

            if (result != null) {
                String fileUrl = "https://" + bucketName + "." + endpoint.replaceFirst("https://", "") + "/" + objectName;
                logger.info("File uploaded successfully to: {}", fileUrl);
                obj.put("fileUrl",fileUrl);
                obj.put("fileName",uniqueFilename + fileExtension);
                return obj;
            } else {
                logger.error("Failed to upload stream (original filename: {}).", filename);
                return null;
            }

        } catch (Exception e) {
            logger.error("Error during OSS upload of stream (original filename: {}): {}", filename, e.getMessage(), e);
            return null;
        } finally {
            // Shutdown OSS client
            try {
                OSS ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);
                ossClient.shutdown();
            } catch (Exception e) {
                logger.error("Error shutting down OSS client.", e);
            }
        }
    }

    /**
     * Overloaded method if you don't have the original filename.
     *
     * @param inputStream The InputStream to upload.
     * @return The URL of the uploaded file on OSS, or null if upload fails.
     */
    public JSONObject uploadFileStream(InputStream inputStream) {
        return uploadFile(inputStream, "file.xlsx");
    }
}
