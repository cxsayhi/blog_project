package org.example.DTO;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.Date;
@Data
public class ReplyReturn {

    private Long id;
    private Long commentId;
    private Long fromUserId;
    private Long toUserId;
    @NotBlank
    private String content;
    private Integer checked;
    private Date createdAt;
    private String fromUsername;
    private String toUsername;
}
