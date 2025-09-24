package org.example.controller;

import org.example.DTO.BlogRequest;
import org.example.entity.R;
import org.example.enumerate.Renum;
import org.example.pojo.Blog;
import org.example.pojo.Draft;
import org.example.pojo.Tag;
import org.example.service.DraftService;
import org.example.utils.RUtils;
import org.example.utils.ThreadLocalUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/draft")
public class DraftController {
    @Autowired
    private DraftService draftService;
    @PostMapping("/saveDraft")
    @Transactional
    public R saveDraft(@RequestBody Draft draftRequest) {
        Map<String, Object> user = ThreadLocalUtil.get(); // get current user from JWT
        Long userId = Long.valueOf(user.get("id").toString());

        Draft draft = new Draft();
        draft.setUserId(userId);
        draft.setTitle(draftRequest.getTitle());
        draft.setContent(draftRequest.getContent());
        draft.setTags(draftRequest.getTags());
        draftService.insertDraft(draft);
        return RUtils.success();
    }

    //findUserDraft
    @GetMapping("/findDraftByUser")
    public R<List<Draft>> findDraftByUser(@RequestParam Long userId) {
        List<Draft> list = draftService.findByUserId(userId);
        return RUtils.success(list);
    }

    //DeleteBlogs
    //删除blogs
    @DeleteMapping("/deleteDraft")
    @Transactional
    //
    public R deleteDraft(@RequestParam Long draftId) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long userId = ((Number) claims.get("id")).longValue();
        Long fetchedUserId = draftService.findCreatorIdByDraftId(draftId);
        if (!userId.equals(fetchedUserId)) {
            return RUtils.Err(Renum.UNKNOWN_ERROR.getCode(), "删除失败");
        }
        draftService.deleteDraft(draftId);
        return RUtils.success();
    }
    @GetMapping("checkDraft")
    public R<Draft> checkDraft(@RequestParam Long draftId) {
        Draft draft = draftService.checkDraft(draftId);
        return RUtils.success(draft);
    }
}
