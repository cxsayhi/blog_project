package org.example.DTO;

import io.swagger.annotations.ApiModelProperty;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import java.util.Date;

@Data
public class CommentReturn {

    /**
     *
     */
    @ApiModelProperty("")
    private Long id;
    /**
     *
     */
    @ApiModelProperty("")
    private Long blogId;
    /**
     *
     */
    @ApiModelProperty("")
    private Long userId;
    /**
     *
     */
    @Size(max= -1,message="编码长度不能超过-1")
    @ApiModelProperty("")
    @Length(max= -1,message="编码长度不能超过-1")
    private String content;
    /**
     *
     */
    private Integer checked;

    @ApiModelProperty("")
    private Date createdAt;
    private String username;
}
