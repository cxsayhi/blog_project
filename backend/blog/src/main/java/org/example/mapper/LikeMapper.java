package org.example.mapper;

import org.apache.ibatis.annotations.*;
import org.example.DTO.LikeReturn;

@Mapper
public interface LikeMapper {
    @Select("select * from like_table where user_id=#{id} and blog_id=#{blogId}")
    LikeReturn findLike(Long id, Long blogId);
    @Insert("insert into like_table(user_id, blog_id) values (#{id}, #{blogId})")
    void addLike(Long id, Long blogId);
    @Delete("delete from like_table where user_id=#{id} and blog_id=#{blogId}")
    void unLike(Long id, Long blogId);
}
