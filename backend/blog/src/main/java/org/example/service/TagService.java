package org.example.service;
import org.example.entity.R;
import org.example.pojo.Tag;

import java.util.List;

public interface TagService {
    Tag findByName(String name);

    void add(String name);

    List<Tag> list();

    void deleteTags(List<Long> ids);
    void deleteBlogTagPairs(Long blogId, List<Long> tagIds);

    List<Long> findTagsByBlogId(Long blogId);
}
