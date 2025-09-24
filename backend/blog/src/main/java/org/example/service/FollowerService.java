package org.example.service;

import org.example.DTO.FollowReturn;
import org.example.DTO.Follower;
import org.example.pojo.User;

import java.util.List;

public interface FollowerService {
    void addFollower(Long followeeId);

     Follower findFollowerById(Long followeeId);

    void unfollow(Long followeeId);

    List<User> showFollower();

    List<User> showFollowing();

    FollowReturn findFollow(Long userId);

    Boolean checkFollowStatus(Long userId);
}
