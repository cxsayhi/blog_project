package org.example.service.Impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.example.DTO.BlogInfoReturn;
import org.example.DTO.BlogTag;
import org.example.DTO.Page;
import org.example.mapper.BlogMapper;
import org.example.pojo.Blog;
import org.example.pojo.Tag;
import org.example.service.BlogService;
import org.example.utils.ThreadLocalUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class BlogServiceImpl implements BlogService {
    @Autowired
    private BlogMapper blogMapper;
    @Override
    public void insert(Blog blog) {
        blogMapper.insert(blog);
    }

    @Override
    public List<Blog> findByUserId(Long userId) {
        return blogMapper.findByUserId(userId);
    }

    @Override
    public void editContent(Blog blog) {
        blogMapper.editContent(blog);
    }

    @Override
    public Blog findById(Long id) {
        Blog blog = blogMapper.findById(id);
        return blog;
    }

    @Override
    public BlogInfoReturn checkInfoById(Long id) {
        BlogInfoReturn blogInfoReturn = blogMapper.checkInfoById(id);
        return blogInfoReturn;
    }

    @Override
    public void deleteBlog(Long id) {
        blogMapper.deleteById(id);
    }

    @Override
    public Long findCreatorById(Long blogId) {
        Long id = blogMapper.findCreatorById(blogId);
        return id;
    }

    @Override
    public void addViewCount(Long id) {
        blogMapper.addViewCount(id);
    }

    @Override
    public void addTagsToBlog(List<Long> tags, Long id) {
        if (tags == null || tags.size() == 0) {
            return;
        }
        List<BlogTag> list = new ArrayList<>();
        for (Long tag : tags) {
            BlogTag blogTag = new BlogTag();
            blogTag.setBlogId(id);
            blogTag.setTagId(tag);
            list.add(blogTag);
        }
        blogMapper.insertBatchTags(list);
    }

    @Override
    public List<Tag> findUnusedTagsById(Long id) {
        return blogMapper.findUnusedTags(id);
    }

    @Override
    public List<BlogInfoReturn> searchBlog(String key) {
        return blogMapper.searchBlog(key);
    }

    @Override
    public void addURLToContent(Long blogId, String url) {
        blogMapper.addURLToContent(blogId, url);
    }

    @Override
    public List<BlogInfoReturn> listBlog() {
        List<BlogInfoReturn> list = blogMapper.listBlog();
        return list;
    }

    @Override
    public List<BlogInfoReturn> listBlogByPopularity() {
        List<BlogInfoReturn> list = blogMapper.listBlogByPopularity();
        return list;
    }

    @Override
    public List<BlogInfoReturn> listMyBlog() {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long userId = ((Number) claims.get("id")).longValue();
        List<BlogInfoReturn> lists = blogMapper.listMyBlog(userId);
        return lists;
    }

    @Override
    public List<BlogInfoReturn> findLikedBlog() {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long userId = ((Number) claims.get("id")).longValue();
        List<BlogInfoReturn> lists = blogMapper.findLikedBlog(userId);
        return lists;
    }

    @Override
    public List<Tag> findUsedTagsById(Long id) {
        return blogMapper.findUsedTags(id);
    }

    @Override
    public List<BlogInfoReturn> listMyBlogByTimeAsc() {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long userId = ((Number) claims.get("id")).longValue();
        List<BlogInfoReturn> lists = blogMapper.listMyBlogByTimeAsc(userId);
        return lists;
    }

    @Override
    public List<BlogInfoReturn> getUserBlogs(Long userId) {
        List<BlogInfoReturn> lists = blogMapper.getUserBlogs(userId);
        return lists;
    }

    @Override
    public List<Long> findLikeIdsByBlogId(Long blogId) {
        List<Long> likeIds = blogMapper.findLikeIdsByBlogId(blogId);
        return likeIds;
    }

    @Override
    public void deleteBlogLikePairs(List<Long> likeIds) {
        blogMapper.deleteBlogLikePairs(likeIds);
    }

    public Page<BlogInfoReturn> getAllBlogsPaginated(int pageNum, int pageSize) {
        // PageHelper uses 1-based indexing for page numbers.
        // If your controller uses 0-based (e.g., page=0 is the first page),
        // then you need to add 1 to the pageNum for PageHelper.
        PageHelper.startPage(pageNum + 1, pageSize);

        // This call to listBlog() will now be paginated by PageHelper
        List<BlogInfoReturn> blogs = blogMapper.listBlog();

        // Get PageInfo from the paginated result
        PageInfo<BlogInfoReturn> pageInfo = new PageInfo<>(blogs);

        // Map PageInfo to your custom Page DTO
        Page<BlogInfoReturn> customPage = new Page<>();
        customPage.setContent(pageInfo.getList());
        customPage.setTotalElements(pageInfo.getTotal());
        customPage.setTotalPages(pageInfo.getPages());
        customPage.setCurrentPage(pageInfo.getPageNum() - 1); // Convert back to 0-indexed for consistency
        customPage.setPageSize(pageInfo.getPageSize());
        customPage.setHasNext(pageInfo.isHasNextPage());
        customPage.setHasPrevious(pageInfo.isHasPreviousPage());
        customPage.setFirstPage(pageInfo.isIsFirstPage());
        customPage.setLastPage(pageInfo.isIsLastPage());

        return customPage;
    }

    @Override
    public void addToBrowseHistory(Long userId, Long blogId) {
        blogMapper.addToBrowseHistory(userId, blogId);
    }

//    @Override
//    public List<BlogInfoReturn> getBlogsByTag(Long tagId) {
//        List<BlogInfoReturn> list = blogMapper.getBlogsBytag(tagId);
//        return list;
//
//    }

}
