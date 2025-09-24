package org.example.DTO;

import lombok.Data;

import java.util.Date;
@Data
public class LikeReturn {
    private Long id;
    private Long userId;
    private Long blogId;
    private Date createdAt;
}
