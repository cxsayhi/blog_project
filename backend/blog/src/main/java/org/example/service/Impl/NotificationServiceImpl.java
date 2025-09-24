package org.example.service.Impl;

import org.example.DTO.ReplyRequest;
import org.example.mapper.NotificationMapper;
import org.example.pojo.Comment;
import org.example.service.NotificationService;
import org.example.utils.ThreadLocalUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class NotificationServiceImpl implements NotificationService {
    @Autowired
    private NotificationMapper notificationMapper;
    @Override
    public void addReply(ReplyRequest request) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long id = ((Number) claims.get("id")).longValue();
        notificationMapper.addReply(request, id);
    }

    @Override
    public void addComment(Comment comment, Long creatorId) {
        notificationMapper.addComment(comment, creatorId);
    }
}
