package org.example.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.example.DTO.BlogDoc;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface BrowseHistoryMapper {

    @Select("""
        SELECT b.id, b.user_id, b.title, b.content, bh.created_at
        FROM browse_history bh
        JOIN blog b ON bh.blog_id = b.id
        WHERE bh.user_id = #{userId}
          AND bh.created_at >= #{since}
        ORDER BY bh.created_at DESC
        LIMIT #{limit}
        """)
    List<BlogDoc> selectRecentBlogs(@Param("userId") Long userId, @Param("since") LocalDateTime since, @Param("limit") int limit);

}