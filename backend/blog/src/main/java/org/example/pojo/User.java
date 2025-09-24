package org.example.pojo;

import com.baomidou.mybatisplus.annotation.TableName;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Size;
import java.util.Date;

@NoArgsConstructor
@Data
@AllArgsConstructor
@TableName("user")
public class User {
    private Long id;
    @Size(max = 50)
    @NotBlank
    private String username;
    @Size(max = 100)
    @NotBlank
    private String email;
    @NotBlank
    private String password;
    private String avatarUrl;
    private String bio;
    @NotBlank
    private String role;
    private Date createdAt;
    private Date updatedAt;
}
