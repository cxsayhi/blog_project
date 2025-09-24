package org.example.pojo;

import com.baomidou.mybatisplus.annotation.TableName;
import jakarta.validation.constraints.Size;

import java.io.Serializable;

import java.util.Date;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

/**
* 
* @TableName comment
*/
@TableName("comment")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Comment implements Serializable {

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

}
