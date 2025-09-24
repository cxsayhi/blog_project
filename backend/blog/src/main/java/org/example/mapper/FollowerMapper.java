package org.example.mapper;

import org.apache.ibatis.annotations.*;
import org.example.DTO.FollowReturn;
import org.example.DTO.Follower;
import org.example.pojo.User;

import java.util.List;

@Mapper
public interface FollowerMapper {
    @Insert("insert into follower(follower_id, followee_id) values (#{myId}, #{followeeId})")
    void addFollower(Long followeeId, Long myId);
    @Select("select * from follower where followee_id=#{followeeId} and follower_id=#{myId}")
    Follower find(Long followeeId, Long myId);
    @Delete("delete from follower where follower_id=#{myId} and followee_id=#{followeeId}")
    void unfollow(Long followeeId, Long myId);
    @Select("select * from user where id in (select follower.follower_id from follower where followee_id = #{myId})")
    List<User> showFollower(Long myId);
    @Select("select * from user where id in (select follower.followee_id from follower where follower_id = #{myId})")
    List<User> showFollowing(Long myId);
    @Select("select * from follower where follower_id = #{myId} and followee_id=#{userId}")
    FollowReturn findFollow(@Param("myId") Long myId, @Param("userId") Long userId);
    @Select("select * from follower where follower_id=#{myId} and followee_id=#{userId}")
    FollowReturn checkFollowStatus(@Param("myId") Long myId,@Param("userId") Long userId);
}
