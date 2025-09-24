package org.example.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.example.entity.R;
import org.example.pojo.Tag;

import java.util.List;

@Mapper
public interface TagMapper {
    @Select("select * from tag where name=#{name}")
    Tag findByName(String name);
    @Insert("insert into tag(name) values (#{name})")
    void add(String name);
    @Select("select * from tag")
    List<Tag> list();

    void deleteTags(List<Long> ids);

    void deleteBlogTagPairs(Long blogId, List<Long> tagIds);
    @Select("select tag_id from blog_tag where blog_id=#{blogId}")
    List<Long> findTagsByBlogId(Long blogId);
}
