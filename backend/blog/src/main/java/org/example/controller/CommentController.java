package org.example.controller;

import org.example.DTO.CommentReturn;
import org.example.entity.R;
import org.example.enumerate.Renum;
import org.example.pojo.Comment;
import org.example.pojo.Reply;
import org.example.service.BlogService;
import org.example.service.CommentService;
import org.example.service.NotificationService;
import org.example.service.ReplyService;
import org.example.utils.RUtils;
import org.example.utils.ThreadLocalUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/comment")
public class CommentController {
    @Autowired
    private CommentService commentService;
    @Autowired
    private ReplyService replyService;
    @Autowired
    private NotificationService notificationService;
    @Autowired
    private BlogService blogService;
    //createComments
    @PostMapping("/createComment")
    @Transactional
    public R createComment(@RequestBody Comment comment) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long id = ((Number) claims.get("id")).longValue();
        comment.setUserId(id);
        comment.setCreatedAt(new Date());
        try {
            commentService.add(comment);
            //add notification
            //find the creator of the blog
            Long creatorId = blogService.findCreatorById(comment.getBlogId());
            notificationService.addComment(comment,creatorId);
        } catch (RuntimeException e) {
            return RUtils.Err(Renum.UNKNOWN_ERROR.getCode(), e.getMessage());
        }
        return RUtils.success();
    }
    //listCommentsOfaBlog
    @GetMapping("/listComment")
    public R<List<CommentReturn>> ListComment(Long blogId) {
        List<CommentReturn> list = commentService.list(blogId);
        return RUtils.success(list);
    }
    //deleteComments
    @DeleteMapping("/deleteComment")
    @Transactional
    public R deleteComment(@RequestParam Long commentId) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long id = ((Number) claims.get("id")).longValue();
        Comment comment = commentService.findById(commentId);
        if(!comment.getUserId().equals(id)) {
            return RUtils.Err(Renum.UNKNOWN_ERROR.getCode(), "无法删除评论");
        }
        replyService.deleteAllReplyByCommentId(comment.getId());
        commentService.deleteComment(commentId);
        return RUtils.success();
    }

    //list unchecked comments
    @GetMapping("/listUncheckedComment")
    public R<List<Comment>> ListUncheckedComment(){
        List<Comment> list = commentService.listUnchecked();
        return RUtils.success(list);
    }
    //read comments
    @PutMapping("/readComment")
    public R readComment(@RequestParam Long id) {
        commentService.readComment(id);
        return RUtils.success();
    }
    @DeleteMapping("/admin/deleteComment")
    public R adminDeleteComment(@RequestParam Long commentId) {
        Comment comment = commentService.findById(commentId);
        replyService.deleteAllReplyByCommentId(comment.getId());
        commentService.deleteComment(commentId);
        return RUtils.success();
    }
}
