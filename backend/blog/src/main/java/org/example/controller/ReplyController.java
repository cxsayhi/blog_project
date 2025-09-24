package org.example.controller;

import org.example.DTO.ReplyRequest;
import org.example.DTO.ReplyReturn;
import org.example.entity.R;
import org.example.enumerate.Renum;
import org.example.pojo.Reply;
import org.example.service.NotificationService;
import org.example.service.ReplyService;
import org.example.utils.RUtils;
import org.example.utils.ThreadLocalUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/reply")
public class ReplyController {
    @Autowired
    private ReplyService replyService;
    @Autowired
    private NotificationService notificationService;
    //createReply
    @PostMapping("/createReply")
    public R createReply(@RequestBody ReplyRequest request) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long id = ((Number) claims.get("id")).longValue();
        try {
            replyService.add(request, id);
        } catch (RuntimeException e) {
            return RUtils.Err(Renum.UNKNOWN_ERROR.getCode(), e.getMessage());
        }
        //add notification
        notificationService.addReply(request);
        return RUtils.success();
    }
    //DeleteReply
    @DeleteMapping("/deleteReply")
    public R deleteReply(@RequestParam Long id) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long id1 = ((Number) claims.get("id")).longValue();
        Reply reply = replyService.findById(id);

        if(!id1.equals(reply.getFromUserId())) {
            return RUtils.Err(Renum.UNKNOWN_ERROR.getCode(), "无法删除这条回复");
        }
        replyService.deleteById(id);
        return RUtils.success();
    }
    //find unchecked reply
    @GetMapping("/findUncheckedReply")
    public R<List<Reply>> findUncheckedReply() {
        List<Reply> res = replyService.findUncheckedReply();
        return RUtils.success(res);
    }
    //read replies
    @PutMapping("/readReply")
    public R readReply(@RequestParam Long id) {
        replyService.readReply(id);
        return RUtils.success();
    }
    //listReplies
    @GetMapping("/listReply")
    public R<List<ReplyReturn>> listReplies(@RequestParam Long commentId) {
        List<ReplyReturn>  list = replyService.findReplyByCommentId(commentId);
        return RUtils.success(list);
    }
    @DeleteMapping("/admin/deleteReply")
    public R adminDeleteReply(@RequestParam Long id) {
        replyService.deleteById(id);
        return RUtils.success();
    }
}
