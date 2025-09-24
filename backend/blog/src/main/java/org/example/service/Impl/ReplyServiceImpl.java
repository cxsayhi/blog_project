package org.example.service.Impl;

import org.example.DTO.ReplyRequest;
import org.example.DTO.ReplyReturn;
import org.example.entity.R;
import org.example.mapper.ReplyMapper;
import org.example.pojo.Reply;
import org.example.service.ReplyService;
import org.example.utils.ThreadLocalUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ReplyServiceImpl implements ReplyService {
    @Autowired
    private ReplyMapper replyMapper;
    @Override
    public List<ReplyReturn> checkReply(Long id) {
        return replyMapper.findReply(id);
    }

    @Override
    public void deleteAllReplyByCommentId(Long id) {
        replyMapper.deleteAllReplyById(id);
    }

    @Override
    public void add(ReplyRequest request, Long fromUserId) {
        Reply reply = new Reply();
        reply.setCommentId(request.getCommentId());
        reply.setFromUserId(fromUserId);
        reply.setToUserId(request.getToUserId());
        reply.setContent(request.getContent());
        replyMapper.add(reply);
    }

    @Override
    public Reply findById(Long id) {
        return replyMapper.findById(id);
    }

    @Override
    public void deleteById(Long id) {
        replyMapper.deleteById(id);
    }

    @Override
    public List<Reply> findUncheckedReply() {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long id = ((Number) claims.get("id")).longValue();
        return replyMapper.findUnchecked(id);
    }

    @Override
    public void readReply(Long id) {
        replyMapper.readReply(id);
    }

    @Override
    public List<ReplyReturn> findReplyByCommentId(Long commentId) {
        replyMapper.findReplyByCommentId(commentId);
        return replyMapper.findReply(commentId);
    }

    @Override
    public void deleteReplyByBlogId(List<Long> commentList) {
        replyMapper.deleteReplyByBlogId(commentList);
    }

    @Override
    public List<Reply> findReplyByComments(List<Long> commentList) {
        List<Reply> replies = replyMapper.findReplyByComments(commentList);
        return replies;
    }
}
