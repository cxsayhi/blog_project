package org.example.service;

import org.example.DTO.ReplyRequest;
import org.example.pojo.Comment;

public interface NotificationService {
    void addReply(ReplyRequest request);

    void addComment(Comment comment, Long creatorId);
}
