package org.example.mapper;

import org.apache.ibatis.annotations.*;
import org.example.DTO.CommentReturn;
import org.example.pojo.Comment;
import org.example.pojo.Reply;

import java.util.List;

@Mapper
public interface CommentMapper {
    @Insert("insert into comment(blog_id, user_id, content, created_at) VALUES (#{blogId}, #{userId}, #{content}, #{createdAt})")
    void add(Comment comment);
    @Select("select comment.id, comment.blog_id, comment.user_id, comment.content, comment.checked, comment.created_at, user.username as username from comment join user on comment.user_id = user.id where blog_id = #{id}")
    List<CommentReturn> list(Long id);
    @Delete("delete from comment where id=#{id}")
    void deleteById(Long id);
    @Select("select * from comment c join blog b on c.blog_id = b.id where b.user_id=#{id} and checked = 0")
    List<Comment> findUnchecked(Long id);
    @Update("update comment set checked = 1 where id = #{id}")
    void readComment(Long id);
    @Select("select * from comment where id=#{commentId}")
    Comment findById(Long commentId);
    @Delete("delete from comment where blog_id=#{blogId}")
    void deleteByBlogId(Long blogId);
    @Select("select id from comment where blog_id=#{blogId}")
    List<Long> findByBlogId(Long blogId);
}
