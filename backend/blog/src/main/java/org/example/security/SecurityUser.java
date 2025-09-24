package org.example.security;

import org.example.pojo.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 自定义 SecurityUser 类，实现 UserDetails 接口，用于 Spring Security 获取用户详细信息。
 * 封装了你的 User 实体，并提供了权限信息。
 */
public class SecurityUser implements UserDetails {

    private final User user; // 你的用户实体

    public SecurityUser(User user) {
        this.user = user;
    }

    public User getUser() {
        return user;
    }

    /**
     * 返回用户的权限列表。
     * 你的用户表中的 'role' 字段是 varchar(20)，假设 '1' 代表普通用户，'2' 代表管理员。
     * Spring Security 建议权限以 "ROLE_" 开头。
     * 例如：ROLE_USER, ROLE_ADMIN
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // 根据你的 role 字段映射权限
        String roleCode = user.getRole();
        String roleName;
        if ("2".equals(roleCode)) {
            roleName = "ROLE_ADMIN"; // 管理员角色
        } else {
            roleName = "ROLE_USER"; // 普通用户角色 (默认 '1' 或其他)
        }
        return Collections.singletonList(new SimpleGrantedAuthority(roleName));
    }

    /**
     * 返回用户的密码。
     * 注意：这里返回的是数据库中已加密的密码。
     */
    @Override
    public String getPassword() {
        return user.getPassword();
    }

    /**
     * 返回用户的用户名（这里使用 email 作为用户名）。
     */
    @Override
    public String getUsername() {
        return user.getEmail(); // 使用 email 作为 Spring Security 的用户名
    }
}
