package org.example.DTO;

import io.swagger.annotations.ApiModelProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.example.pojo.Tag;
import org.hibernate.validator.constraints.Length;

import java.util.Date;
import java.util.List;

@Data
public class BlogInfoReturn {
    private Long id;
    @NotBlank(message="[]不能为空")
    private Long userId;
    private String username;
    private String email;
    @NotBlank(message="[]不能为空")
    @Size(max= 200,message="编码长度不能超过200")
    @Length(max= 200,message="编码长度不能超过200")
    private String title;
    @NotBlank(message="[]不能为空")
    @Size(max= -1,message="编码长度不能超过-1")
    @Length(max= -1,message="编码长度不能超过-1")
    private String content;
    private Integer viewCount;
    @ApiModelProperty("")
    private Integer likeCount;
    @ApiModelProperty("")
    private Date createdAt;
    @ApiModelProperty("")
    private Date updatedAt;
    private List<Tag> tags;
}
