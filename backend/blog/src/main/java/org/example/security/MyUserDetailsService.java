package org.example.security;

import org.example.pojo.User;
import org.example.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * 自定义 UserDetailsService，用于从数据库加载用户。
 */
@Service
public class MyUserDetailsService implements UserDetailsService {

    @Autowired
    private UserService userService; // 注入你的 UserService，用于查询用户

    /**
     * 根据用户名（这里是 email）加载用户详细信息。
     * @param username 用户的 email
     * @return UserDetails 对象
     * @throws UsernameNotFoundException 如果用户未找到
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userService.findUserByEmail(username); // 使用 email 查询用户
        if (user == null) {
            throw new UsernameNotFoundException("User not found with email: " + username);
        }
        return new SecurityUser(user); // 返回自定义的 SecurityUser
    }
}