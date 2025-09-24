package org.example.controller;

import org.apache.ibatis.annotations.Update;
import org.example.DTO.FollowReturn;
import org.example.entity.R;
import org.example.enumerate.Renum;
import org.example.pojo.User;
import org.example.service.FollowerService;
import org.example.service.UserService;
import org.example.utils.RUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("follower")
public class FollowerController {
    @Autowired
    private FollowerService followerService;
    @Autowired
    private UserService userService;
    //follow
    @PostMapping("/follow")
    public R follow(@RequestParam Long userId) {
        if(userService.findUserById(userId) == null) {
            return RUtils.Err(Renum.USER_NOT_EXIST.getCode(), "关注用户不存在");
        }
        if (followerService.findFollowerById(userId)!=null) {
            return RUtils.Err(Renum.UNKNOWN_ERROR.getCode(), "无法重复关注");
        }
        followerService.addFollower(userId);
        return RUtils.success();
    }
    //unfollow
    @PostMapping("/unfollow")
    public R unfollow(@RequestParam Long userId) {
        if(userService.findUserById(userId) == null) {
            return RUtils.Err(Renum.USER_NOT_EXIST.getCode(), "取消关注的用户不存在");
        }
        followerService.unfollow(userId);
        return RUtils.success();
    }
    //showList
    @GetMapping("showFollower")
    public R<List<User>> showFollower() {
        List<User> users = followerService.showFollower();
        return RUtils.success(users);
    }
    //showFollowing
    @GetMapping("/showFollowing")
    public R<List<User>> showFollowing() {
        List<User> users = followerService.showFollowing();
        return RUtils.success(users);
    }

    //followUser
    @Transactional
    @PostMapping("toggleFollow")
    public R toggleFollow(@RequestParam Long userId) {
    FollowReturn followReturn ;
    try {
        followReturn = followerService.findFollow(userId);
        if (followReturn == null) {
            followerService.addFollower(userId);
        } else {
            followerService.unfollow(userId);
        }
    } catch (RuntimeException e) {
        return RUtils.Err(Renum.UNKNOWN_ERROR.getCode(), e.getMessage());
    }
        return RUtils.success();

    }
    //查看是否已关注用户
    @GetMapping("/checkFollowStatus")
    public R checkFollowStatus(@RequestParam Long userId) {
        Boolean res = followerService.checkFollowStatus(userId);
        return RUtils.success(res);
    }
}
