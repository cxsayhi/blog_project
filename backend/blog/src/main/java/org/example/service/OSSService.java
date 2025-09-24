package org.example.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface OSSService {
    public String uploadAvatar(MultipartFile file) throws IOException;

    String uploadBlogImage(MultipartFile file) throws IOException;

    void deleteFile(String url);
}