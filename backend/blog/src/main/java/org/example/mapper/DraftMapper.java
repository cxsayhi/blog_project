package org.example.mapper;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.example.pojo.Draft;

import java.util.List;

@Mapper
public interface DraftMapper {
    @Insert("insert into draft(user_id, title, content) values (#{userId}, #{title}, #{content}) ")
    void insertDraft(Draft draft);
    @Select("select * from draft where user_id = #{userId}")
    List<Draft> findByUserId(Long userId);
    @Delete("delete from draft where id=#{draftId}")
    void deleteDraft(Long draftId);
    @Select("select * from draft where id=#{draftId}")
    Draft findDraftById(Long draftId);
    @Select("select user_id from draft where id=#{draftId}")
    Long findCreatorIdByDraftId(Long draftId);
}
