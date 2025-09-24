package org.example.pojo;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

import java.util.Date;
import java.util.List;
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("draft")
public class Draft {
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
    private List<Long> tags;
}
