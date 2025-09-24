package org.example.service.Impl;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import org.example.config.OSSProperties;
import org.example.service.OSSService;
import org.example.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

@Service
public class OSSServiceImpl implements OSSService {

    @Autowired
    private OSSProperties ossProperties;

    public String uploadAvatar(MultipartFile file) throws IOException {
        // 构建客户端
        OSS ossClient = new OSSClientBuilder().build(
                ossProperties.getEndpoint(),
                ossProperties.getAccessKeyId(),
                ossProperties.getAccessKeySecret()
        );

        String originalName = file.getOriginalFilename();
        String suffix = originalName.substring(originalName.lastIndexOf("."));
        String objectName = "avatar/" + UUID.randomUUID() + suffix;

        ossClient.putObject(
                ossProperties.getBucketName(),
                objectName,
                file.getInputStream()
        );
        ossClient.shutdown();

        return ossProperties.getUrlPrefix() + objectName;
    }

    public String uploadBlogImage(MultipartFile file) throws IOException {
        OSS ossClient = new OSSClientBuilder().build(
                ossProperties.getEndpoint(),
                ossProperties.getAccessKeyId(),
                ossProperties.getAccessKeySecret()
        );

        String suffix = file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf("."));
        String fileName = "blog/imgs/" + UUID.randomUUID() + suffix;

        ossClient.putObject(ossProperties.getBucketName(), fileName, file.getInputStream());
        ossClient.shutdown();

        return ossProperties.getUrlPrefix() + fileName;
    }
    public void deleteFile(String objectName) {
        OSS ossClient = new OSSClientBuilder().build(
                ossProperties.getEndpoint(),
                ossProperties.getAccessKeyId(),
                ossProperties.getAccessKeySecret()
        );

        // 删除文件
        if (ossClient.doesObjectExist(ossProperties.getBucketName(), objectName)) {
            ossClient.deleteObject(ossProperties.getBucketName(), objectName);
            System.out.println("File deleted: " + objectName);
        } else {
            System.out.println("File not found: " + objectName);
        }

        ossClient.shutdown();
    }
}
