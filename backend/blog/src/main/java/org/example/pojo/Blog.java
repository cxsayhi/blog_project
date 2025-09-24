package org.example.pojo;

import com.baomidou.mybatisplus.annotation.TableName;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.io.Serializable;

import java.util.Date;
import java.util.List;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

/**
* 
* @TableName blog
*/
@TableName("blog")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Blog implements Serializable {

    private Long id;
    @NotBlank(message="[]不能为空")
    private Long userId;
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
    private List<Long> tags;
}
