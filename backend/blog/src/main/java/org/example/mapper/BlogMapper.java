package org.example.mapper;

import org.apache.ibatis.annotations.*;
import org.example.DTO.BlogInfoReturn;
import org.example.DTO.BlogTag;
import org.example.pojo.Blog;
import org.example.pojo.Tag;

import java.util.List;

@Mapper
public interface BlogMapper {
    void insert(Blog blog);
    @Select("select user_id, title, content, view_count, created_at from blog where id=#{userId} order by created_at DESC")
    List<Blog> findByUserId(Long userId);
    @Update("update blog set content = #{content} where id=#{id}")
    void editContent(Blog blog);
    @Select("select * from blog where id=#{id}")
    Blog findById(Long id);
    @Delete("delete from blog where id=#{id}")
    void deleteById(Long id);
    @Select("select blog.user_id from blog where id=#{blogId}")
    Long findCreatorById(Long blogId);
    @Update("update blog set view_count = view_count + 1 where id = #{id}")
    void addViewCount(Long id);
    @Select("select * from tag where id not in (select tag_id from blog_tag where blog_id = #{id})")
    List<Tag> findUnusedTags(Long id);

    void insertBatchTags(@Param("list") List<BlogTag> list);
    @Select("select blog.id, blog.title, blog.content, blog.view_count, blog.like_count, blog.created_at, blog.updated_at, user.username, user.email from blog join user on blog.user_id = user.id where title like concat('%', #{key}, '%') or content like concat('%', #{key}, '%') or user.username like concat('%', #{key}, '%') order by created_at desc")
    List<BlogInfoReturn> searchBlog(String key);
    @Update("update blog set like_count=like_count+1 where id=#{blogId}")
    void addLikeCount(Long id, Long blogId);
    @Update("update blog set like_count=like_count-1 where id=#{blogId}")
    void reduceLikeCount(Long id, Long blogId);
    @Update("UPDATE blog SET content = CONCAT(content, #{url}) WHERE id = #{id}")
    void addURLToContent(Long id, String url);
    @Select("select blog.id, blog.title, blog.content, blog.view_count, blog.like_count, blog.created_at, blog.updated_at, user.username from blog join user on blog.user_id = user.id order by blog.created_at desc")
    List<BlogInfoReturn> listBlog();
    @Select("select blog.id, blog.title, blog.content, blog.view_count, blog.like_count, blog.created_at, blog.updated_at, user.username, user.id as userId, user.email from blog join user on blog.user_id = user.id where blog.id=#{id} ")
    BlogInfoReturn checkInfoById(Long id);
    @Select("select blog.id, blog.title, blog.content, blog.view_count, blog.like_count, blog.created_at, blog.updated_at, user.username from blog join user on blog.user_id = user.id order by blog.view_count desc limit 10")
    List<BlogInfoReturn> listBlogByPopularity();
    @Select("select blog.id, blog.title, blog.content, blog.view_count, blog.like_count, blog.created_at, blog.updated_at, user.username from blog join user on blog.user_id = user.id where user.id=#{userId} order by blog.created_at desc")
    List<BlogInfoReturn> listMyBlog(@Param("userId")Long userId);
    @Select("select blog.id, blog.title, blog.content, blog.view_count, blog.like_count, blog.created_at, blog.updated_at, user.username from blog join user where blog.id in (select blog_id from like_table where like_table.user_id=#{userId}) and user.id = #{userId} order by created_at desc")
    List<BlogInfoReturn> findLikedBlog(@Param("userId")Long userId);
    @Select("select * from tag where id in (select tag_id from blog_tag where blog_id = #{id})")
    List<Tag> findUsedTags(Long id);
    @Select("select blog.id, blog.title, blog.content, blog.view_count, blog.like_count, blog.created_at, blog.updated_at, user.username from blog join user on blog.user_id = user.id where user.id=#{userId} order by blog.created_at")
    List<BlogInfoReturn> listMyBlogByTimeAsc(Long userId);
    @Select("select id, user_id, title, content, view_count, like_count, created_at, updated_at from blog where user_id=#{userId}")
    List<BlogInfoReturn> getUserBlogs(Long userId);
    @Select("select id from like_table where blog_id=#{blogId}")
    List<Long> findLikeIdsByBlogId(Long blogId);

    void deleteBlogLikePairs(List<Long> likeIds);
    @Insert("insert into browse_history(user_id, blog_id) values (#{userId}, #{blogId})")
    void addToBrowseHistory(Long userId, Long blogId);
//    @Select("select * from blog join blog_tag on blog.id = blog_tag.blog_id where blog_tag.tag_id=#{tagId}")
//    List<BlogInfoReturn> getBlogsBytag(Long tagId);
}
