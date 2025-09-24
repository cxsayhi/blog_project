package org.example.DTO;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import javax.validation.constraints.Size;
@Data
public class RegisterRequest {
    private String username;
    private String email;
    private String password;
    private String rePassword;
}
