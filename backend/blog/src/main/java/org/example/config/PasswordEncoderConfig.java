package org.example.config; // 你的包名

import org.example.security.MD5PasswordEncoder; // 如果你坚持使用 MD5
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class PasswordEncoderConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        // 强烈推荐使用 BCryptPasswordEncoder
        //return new BCryptPasswordEncoder();

        // 如果你必须兼容现有的 MD5 密码，请使用下面的 MD5PasswordEncoder
        // 但请务必尽快迁移到更安全的加密算法
         return new MD5PasswordEncoder();
    }
}