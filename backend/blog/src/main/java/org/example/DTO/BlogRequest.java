package org.example.DTO;

import lombok.Data;

import java.util.List;

@Data
public class BlogRequest {
    private String title;
    private String content;   // Content includes image URLs from OSS
    private String coverUrl;
    private List<Long> tags;// Optional
}
