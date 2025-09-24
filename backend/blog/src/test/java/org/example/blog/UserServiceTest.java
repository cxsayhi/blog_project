package org.example.blog;

import org.example.mapper.UserMapper;
import org.example.pojo.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
public class UserServiceTest {

    @Autowired
    private UserMapper userMapper;

    private User testUser;

   /* @BeforeEach
    public void setUp() {
        // 创建一个测试用户并插入数据库
        testUser = new User();
        testUser.setUsername("oldUsername");
        testUser.setEmail("testuser@example.com");
        testUser.setPassword("password");
        testUser.setRole("user");
        testUser.setCreatedAt(new java.util.Date());
        testUser.setUpdatedAt(new java.util.Date());
        // 插入到数据库
        userMapper.addUser(testUser);
    }
*/
    @Test
    @Transactional
    public void testUpdateUsername() {
       /* // 调用 updateUsername 方法更新用户名
        String newUsername = "newUsername";
        userMapper.updateUsername(testUser.getId(), newUsername);

        // 从数据库中获取更新后的用户
        User updatedUser = userMapper.findById(testUser.getId());

        // 确保用户不为 null
        assertNotNull(updatedUser, "The user should not be null");

        // 验证用户名是否已经更新
        assertEquals(newUsername, updatedUser.getUsername(), "Username should be updated");

        */
        userMapper.updateUsername(Long.valueOf(1), "ttccxx");
        User user = userMapper.findById(Long.valueOf(1));
        System.out.println(user.getId() + " " + user.getUsername());
    }
}