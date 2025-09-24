package org.example.service;


import org.example.DTO.CommentReturn;
import org.example.pojo.Comment;
import org.example.pojo.Reply;

import java.util.List;

public interface CommentService {

    void add(Comment comment);

    List<CommentReturn> list(Long blogId);



    void deleteComment(Long id);

    List<Comment> listUnchecked();

    void readComment(Long id);

    Comment findById(Long commentId);

    void deleteCommentByBlogId(Long blogId);

    List<Long> findByBlogId(Long blogId);

}
