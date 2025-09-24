package org.example.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.DTO.ReplyRequest;
import org.example.pojo.Comment;

@Mapper
public interface NotificationMapper {
    @Insert("insert into notification(RECEIVER_ID, SENDER_ID, TYPE, TARGET_TYPE, TARGET_ID, CONTENT) VALUES (#{request.toUserId}, #{id}, 'REPLY', 'REPLY', #{request.commentId}, #{request.content})")
    void addReply(@Param("request") ReplyRequest request, @Param("id") Long id);
    @Insert("insert into notification(receiver_id, sender_id, type, target_type, target_id, content) VALUES (#{creatorId}, #{comment.userId}, 'COMMENT', 'BLOG', #{comment.blogId}, #{comment.content} )")
    void addComment(@Param("comment") Comment comment, @Param("creatorId") Long creatorId);
}
