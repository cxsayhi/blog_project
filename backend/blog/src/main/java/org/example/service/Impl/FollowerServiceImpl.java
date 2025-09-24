package org.example.service.Impl;

import org.example.DTO.FollowReturn;
import org.example.DTO.Follower;
import org.example.mapper.FollowerMapper;
import org.example.pojo.User;
import org.example.service.FollowerService;
import org.example.utils.ThreadLocalUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class FollowerServiceImpl implements FollowerService {
    @Autowired
    private FollowerMapper followerMapper;
    @Override
    public void addFollower(Long followeeId) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long myId = ((Number) claims.get("id")).longValue();
        followerMapper.addFollower(followeeId, myId);
    }

    @Override
    public Follower findFollowerById(Long followeeId) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long myId = ((Number) claims.get("id")).longValue();
        return followerMapper.find(followeeId, myId);
    }

    @Override
    public void unfollow(Long followeeId) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long myId = ((Number) claims.get("id")).longValue();
        followerMapper.unfollow(followeeId, myId);
    }

    @Override
    public List<User> showFollower() {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long myId = ((Number) claims.get("id")).longValue();
        List<User> list = followerMapper.showFollower(myId);
        return list;
    }

    @Override
    public List<User> showFollowing() {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long myId = ((Number) claims.get("id")).longValue();
        List<User> list = followerMapper.showFollowing(myId);
        return list;
    }

    @Override
    public FollowReturn findFollow(Long userId) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long myId = ((Number) claims.get("id")).longValue();
        FollowReturn res = followerMapper.findFollow(myId, userId);
        return res;
    }

    @Override
    public Boolean checkFollowStatus(Long userId) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long myId = ((Number) claims.get("id")).longValue();
        FollowReturn followReturn = followerMapper.checkFollowStatus(myId, userId);
        if (followReturn == null) {
            return false;
        }
        return true;
    }
}
