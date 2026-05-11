package com.blog.service.impl;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.DeleteObjectRequest;
import com.blog.config.AliyunOSSConfig;
import com.blog.service.FileService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
public class FileServiceImpl implements FileService {

    private final AliyunOSSConfig ossConfig;

    public FileServiceImpl(AliyunOSSConfig ossConfig) {
        this.ossConfig = ossConfig;
    }

    @Override
    public String uploadFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("文件不能为空");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            throw new IllegalArgumentException("文件名不能为空");
        }

        String extension = "";
        int dotIndex = originalFilename.lastIndexOf(".");
        if (dotIndex > 0) {
            extension = originalFilename.substring(dotIndex);
        }

        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String newFileName = datePath + "/" + UUID.randomUUID().toString().replace("-", "") + extension;

        OSS ossClient = new OSSClientBuilder().build(
                ossConfig.getEndpoint(),
                ossConfig.getAccessKeyId(),
                ossConfig.getAccessKeySecret()
        );

        try {
            ossClient.putObject(ossConfig.getBucketName(), newFileName, file.getInputStream());
            return ossConfig.getUrlPrefix() + "/" + newFileName;
        } catch (IOException e) {
            throw new RuntimeException("文件上传失败: " + e.getMessage());
        } finally {
            ossClient.shutdown();
        }
    }

    @Override
    public void deleteFile(String fileName) {
        OSS ossClient = new OSSClientBuilder().build(
                ossConfig.getEndpoint(),
                ossConfig.getAccessKeyId(),
                ossConfig.getAccessKeySecret()
        );

        try {
            String objectName = fileName.replace(ossConfig.getUrlPrefix() + "/", "");
            ossClient.deleteObject(new DeleteObjectRequest(ossConfig.getBucketName(), objectName));
        } finally {
            ossClient.shutdown();
        }
    }

    @Override
    public String getFileUrl(String fileName) {
        return ossConfig.getUrlPrefix() + "/" + fileName;
    }
}
