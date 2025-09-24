package org.example.DTO;

import lombok.Data;

@Data
public class ReplyRequest {
    private Long commentId;
    private Long toUserId;       // 可选，被回复的用户
    private String content;
}

