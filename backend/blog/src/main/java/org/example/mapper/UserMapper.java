package org.example.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.example.DTO.LikeReturn;
import org.example.pojo.User;

import java.util.List;

@Mapper
public interface UserMapper {
    @Select("select * from user where id=#{id}")
    User findById(Long id);
    @Insert("insert into user(username,email, password, role) values (#{username}, #{email}, #{password}, 1)")
    void addUser(User user);
    @Select("select * from user where email=#{email}")
    User findByEmail(String email);
    @Update("update user set username=#{username} where id=#{id}")
    void updateUsername(Long id, String username);
    @Update("update user set bio=#{bio} where id=#{id}")
    void updateBio(Long id, String bio);
    @Update("update user set password=#{md5String} where id=#{id}")
    void updatePassword(Long id, String md5String);
    @Update("update user set avatar_url=#{avatarUrl} where id = #{id}")
    void addAvatar(Long id, String avatarUrl);
    @Select("select avatar_url from user where id =#{id}")
    String findAvatarById(Long id);
    @Select("select * from like_table where blog_id=#{blogId} and user_id=#{id}")
    LikeReturn getLike(Long blogId, Long id);
    @Select("select id, username, email, user.avatar_url, user.bio, user.created_at from user where username like concat('%', #{key}, '%')")
    List<User> searchUser(String key);
    @Insert("insert into user(username,email, password, role) values (#{username}, #{email}, #{password}, 2)")
    void addAdmin(User user);
}
