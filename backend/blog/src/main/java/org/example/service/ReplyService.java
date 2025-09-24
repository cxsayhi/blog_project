package org.example.service;

import org.example.DTO.ReplyRequest;
import org.example.DTO.ReplyReturn;
import org.example.entity.R;
import org.example.pojo.Reply;

import java.util.List;

public interface ReplyService {

    List<ReplyReturn> checkReply(Long id);

    void deleteAllReplyByCommentId(Long id);

    void add(ReplyRequest request, Long fromUserId);

    Reply findById(Long id);

    void deleteById(Long id);

    List<Reply> findUncheckedReply();

    void readReply(Long id);

    List<ReplyReturn> findReplyByCommentId(Long commentId);

    void deleteReplyByBlogId(List<Long> commentList);

    List<Reply> findReplyByComments(List<Long> commentList);
}
