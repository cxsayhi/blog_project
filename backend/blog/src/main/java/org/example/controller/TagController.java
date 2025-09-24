package org.example.controller;

import org.example.entity.R;
import org.example.enumerate.Renum;
import org.example.pojo.Tag;
import org.example.service.TagService;
import org.example.utils.RUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tag")
public class TagController {
    //createTags
    @Autowired
    private TagService tagService;
    @PostMapping("/add")
    public R addTag(@RequestParam String name) {
        if(tagService.findByName(name) == null) {
            tagService.add(name);
            return RUtils.success();
        }
        return RUtils.Err(Renum.USER_IS_EXISTS.getCode(), "已存在该标签");
    }
    //findAllTags
    @GetMapping("/list")
    public R<List<Tag>> list() {
        List<Tag> list = tagService.list();
        return RUtils.success(list);
    }
    //deleteTags
    @DeleteMapping("/deleteTags")
    public R deleteTags(@RequestBody List<Long> id) {
        tagService.deleteTags(id);
        return RUtils.success();
    }
}
