package org.example.mapper;

import org.apache.ibatis.annotations.*;
import org.example.DTO.ReplyReturn;
import org.example.pojo.Reply;

import java.util.List;

@Mapper
public interface ReplyMapper {
    @Select("SELECT " +
            "r.id, " +
            "r.comment_id, " +
            "r.from_user_id, " +
            "r.to_user_id, " +
            "r.content, " +
            "r.checked, " +
            "r.created_at, " +
            "fu.username AS fromUsername, " + // 发送者用户名
            "tu.username AS toUsername " +     // 接收者用户名
            "FROM reply r " +
            "JOIN user fu ON r.from_user_id = fu.id " + // 第一次 JOIN 获取发送者信息，别名为 fu
            "JOIN user tu ON r.to_user_id = tu.id " +   // 第二次 JOIN 获取接收者信息，别名为 tu
            "WHERE r.comment_id = #{id}")    List<ReplyReturn> findReply(Long id);
    @Delete("delete from reply where comment_id=#{id}")
    void deleteAllReplyById(Long id);
    @Insert("insert into reply(comment_id, from_user_id, to_user_id, checked, content) values (#{commentId}, #{fromUserId}, #{toUserId}, 0, #{content})")
    void add(Reply reply);
    @Select("select * from reply where id=#{id}")
    Reply findById(Long id);
    @Delete("delete from reply where id=#{id}")
    void deleteById(Long id);
    @Select("select * from reply r join comment c on r.comment_id = c.id where r.to_user_id=#{id} and r.checked=0")
    List<Reply> findUnchecked(Long id);
    @Update("update reply set checked = 1 where id = #{id}")
    void readReply(Long id);
    @Select("select * from reply where comment_id=#{commentId} order by created_at desc")
    List<Reply> findReplyByCommentId(Long commentId);

    void deleteReplyByBlogId(List<Long> commentList);
    List<Reply> findReplyByComments(List<Long> commentList);
}
