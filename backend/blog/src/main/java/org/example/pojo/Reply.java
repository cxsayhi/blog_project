package org.example.pojo;

import com.baomidou.mybatisplus.annotation.TableName;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("reply")
public class Reply {

    private Long id;
    private Long commentId;
    private Long fromUserId;
    private Long toUserId;
    @NotBlank
    private String content;
    private Integer checked;
    private Date createdAt;
}
