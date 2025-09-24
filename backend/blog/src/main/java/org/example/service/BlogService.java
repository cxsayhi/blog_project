package org.example.service;

import org.example.DTO.BlogInfoReturn;
import org.example.DTO.Page;
import org.example.pojo.Blog;
import org.example.pojo.Tag;

import java.util.List;

public interface BlogService {
    void insert(Blog blog);

    List<Blog> findByUserId(Long userId);


    void editContent(Blog blog);

    Blog findById(Long id);

    BlogInfoReturn checkInfoById(Long id);

    void deleteBlog(Long id);

    Long findCreatorById(Long blogId);

    void addViewCount(Long id);

    void addTagsToBlog(List<Long> tags, Long id);

    List<Tag> findUnusedTagsById(Long id);

    List<BlogInfoReturn> searchBlog(String key);

    void addURLToContent(Long blogId, String url);

    List<BlogInfoReturn> listBlog();

    List<BlogInfoReturn> listBlogByPopularity();

    List<BlogInfoReturn> listMyBlog();

    List<BlogInfoReturn> findLikedBlog();

    List<Tag> findUsedTagsById(Long id);

    List<BlogInfoReturn> listMyBlogByTimeAsc();

    List<BlogInfoReturn> getUserBlogs(Long userId);

    List<Long> findLikeIdsByBlogId(Long blogId);

    void deleteBlogLikePairs(List<Long> likeIds);

    Page<BlogInfoReturn> getAllBlogsPaginated(int pageNum, int pageSize);

    void addToBrowseHistory(Long userId, Long blogId);

//    List<BlogInfoReturn> getBlogsByTag(Long tagId);
}
