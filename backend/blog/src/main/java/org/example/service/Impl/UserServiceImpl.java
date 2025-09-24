package org.example.service.Impl;

import org.example.DTO.LikeReturn;
import org.example.mapper.BlogMapper;
import org.example.mapper.CommentMapper;
import org.example.mapper.LikeMapper;
import org.example.mapper.UserMapper;
import org.example.pojo.Blog;
import org.example.pojo.User;
import org.example.service.UserService;
import org.example.utils.Md5Util;
import org.example.utils.ThreadLocalUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;
@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private LikeMapper likeMapper;
    @Autowired
    private BlogMapper blogMapper;
    @Override
    public User findUserById(Long id) {
        User user = userMapper.findById(id);
        return user;
    }

    @Override
    public void addUser(User user) {
        user.setCreatedAt(new Date());
        user.setUpdatedAt(new Date());
        userMapper.addUser(user);
    }

    @Override
    public void updateInformation(User user) {

    }

    @Override
    public void updateUsername(String username) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long id = ((Number) claims.get("id")).longValue();
        Date date = new Date();
        userMapper.updateUsername(id, username);
    }

    @Override
    public void updateBio(String bio) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long id = ((Number) claims.get("id")).longValue();
        Date date = new Date();
        userMapper.updateBio(id, bio);
    }

    @Override
    public User findUserByEmail(String email) {
        return userMapper.findByEmail(email);
    }

    @Override
    public void updatePassword(String newPwd) {
        Map<String,Object> claims = ThreadLocalUtil.get();
        Long id = ((Number) claims.get("id")).longValue();
        String md5String = Md5Util.getMD5String(newPwd);
        Date date = new Date();
        userMapper.updatePassword(id,md5String);
    }

    @Override
    public LikeReturn findLike(Long blogId) {
        Map<String,Object> claims = ThreadLocalUtil.get();
        Long id = ((Number) claims.get("id")).longValue();
        LikeReturn likeReturn = likeMapper.findLike(id, blogId);
        return likeReturn;
    }

    @Override
    public void addLike(Long blogId) {
        Map<String,Object> claims = ThreadLocalUtil.get();
        Long id = ((Number) claims.get("id")).longValue();
        likeMapper.addLike(id, blogId);
    }

    @Override
    public void incrementLikeCount(Long blogId) {
        Map<String,Object> claims = ThreadLocalUtil.get();
        Long id = ((Number) claims.get("id")).longValue();
        blogMapper.addLikeCount(id, blogId);
    }

    @Override
    public void unlike(Long blogId) {
        Map<String,Object> claims = ThreadLocalUtil.get();
        Long id = ((Number) claims.get("id")).longValue();
        likeMapper.unLike(id, blogId);
    }

    @Override
    public void decrementLikeCount(Long blogId) {
        Map<String,Object> claims = ThreadLocalUtil.get();
        Long id = ((Number) claims.get("id")).longValue();
        blogMapper.reduceLikeCount(id, blogId);
    }

    @Override
    public void addAvatar(String avatarUrl) {
        Map<String,Object> claims = ThreadLocalUtil.get();
        Long id = ((Number) claims.get("id")).longValue();
        userMapper.addAvatar(id, avatarUrl);
    }

    @Override
    public String findAvatarById() {
        Map<String,Object> claims = ThreadLocalUtil.get();
        Long id = ((Number) claims.get("id")).longValue();
        return userMapper.findAvatarById(id);
    }

    @Override
    public Boolean getLike(Long blogId) {
        Map<String,Object> claims = ThreadLocalUtil.get();
        Long id = ((Number) claims.get("id")).longValue();
        LikeReturn likeReturn = userMapper.getLike(blogId, id);
        if (likeReturn == null) {
            return false;
        } else {
            return true;
        }
    }

    @Override
    public User getSelf() {
        Map<String,Object> claims = ThreadLocalUtil.get();
        Long id = ((Number) claims.get("id")).longValue();
        User user = userMapper.findById(id);
        return user;
    }

    @Override
    public List<User> searchUser(String key) {
        List<User> ls = userMapper.searchUser(key);
        return ls;
    }

    @Override
    public void addAdmin(User user) {
        user.setCreatedAt(new Date());
        user.setUpdatedAt(new Date());
        userMapper.addAdmin(user);
    }
}
