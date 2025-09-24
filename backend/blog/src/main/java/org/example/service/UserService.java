package org.example.service;

import jakarta.validation.constraints.NotBlank;
import org.example.DTO.LikeReturn;
import org.example.pojo.User;
import org.springframework.stereotype.Service;

import java.util.List;

public interface UserService {
    User findUserById(Long id);

    void addUser(User user);

    void updateInformation(User user);

    void updateUsername(String username);

    void updateBio(String bio);

    User findUserByEmail(String email);

    void updatePassword(String newPwd);

    LikeReturn findLike(Long blogId);

    void addLike(Long blogId);

    void incrementLikeCount(Long blogId);

    void unlike(Long blogId);

    void decrementLikeCount(Long blogId);

    void addAvatar(String avatarUrl);

    String findAvatarById();

    Boolean getLike(Long blogId);

    User getSelf();

    List<User> searchUser(String key);

    void addAdmin(User user);
}
