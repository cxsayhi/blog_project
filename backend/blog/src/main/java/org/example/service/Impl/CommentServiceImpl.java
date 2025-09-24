package org.example.service.Impl;

import org.example.DTO.CommentReturn;
import org.example.mapper.CommentMapper;
import org.example.pojo.Comment;
import org.example.pojo.Reply;
import org.example.service.CommentService;
import org.example.utils.ThreadLocalUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class CommentServiceImpl implements CommentService {
    @Autowired
    private CommentMapper commentMapper;
    @Override
    public void add(Comment comment) {
        commentMapper.add(comment);
    }

    @Override
    public List<CommentReturn> list(Long blogId) {
        return commentMapper.list(blogId);
    }

    @Override
    public void deleteComment(Long id) {
        commentMapper.deleteById(id);
    }

    @Override
    public List<Comment> listUnchecked() {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long id = ((Number) claims.get("id")).longValue();
        return commentMapper.findUnchecked(id);
    }

    @Override
    public void readComment(Long id) {
        commentMapper.readComment(id);
    }

    @Override
    public Comment findById(Long commentId) {
        return commentMapper.findById(commentId);
    }

    @Override
    public void deleteCommentByBlogId(Long blogId) {
        commentMapper.deleteByBlogId(blogId);
    }

    @Override
    public List<Long> findByBlogId(Long blogId) {
        List<Long> list = commentMapper.findByBlogId(blogId);
        return list;
    }
}
