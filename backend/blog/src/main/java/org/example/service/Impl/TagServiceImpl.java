package org.example.service.Impl;

import org.example.entity.R;
import org.example.mapper.TagMapper;
import org.example.pojo.Tag;
import org.example.service.TagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TagServiceImpl implements TagService {
    @Autowired
    private TagMapper tagMapper;
    @Override
    public Tag findByName(String name) {
        return tagMapper.findByName(name);
    }

    @Override
    public void add(String name) {
        tagMapper.add(name);
    }

    @Override
    public List<Tag> list() {
        return tagMapper.list();
    }

    @Override
    public void deleteTags(List<Long> ids) {
        tagMapper.deleteTags(ids);
    }

    @Override
    public void deleteBlogTagPairs(Long blogId, List<Long> tagIds) {
        tagMapper.deleteBlogTagPairs(blogId, tagIds);
    }

    @Override
    public List<Long> findTagsByBlogId(Long blogId) {
        List<Long> list = tagMapper.findTagsByBlogId(blogId);
        return list;
    }
}
