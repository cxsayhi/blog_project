package org.example.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.example.DTO.BlogInfoReturn;
import org.example.DTO.BlogRequest;
import org.example.entity.R;
import org.example.enumerate.Renum;
import org.example.pojo.*;
import org.example.security.SecurityUser;
import org.example.service.*;
import org.example.utils.RUtils;
import org.example.utils.ThreadLocalUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.data.domain.Page;


import java.util.Date;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/blog")
@Slf4j
public class BlogController {
    @Autowired
    private BlogService blogService;
    @Autowired
    private ReplyService replyService;
    @Autowired
    private CommentService commentService;
    @Autowired
    private TagService tagService;
    @Autowired
    private OSSService ossService;

    //CreateBlogs
    @PostMapping("/publishBlog")
    @Transactional
    public R publishBlog(@RequestBody BlogRequest blogRequest) {
        Map<String, Object> user = ThreadLocalUtil.get(); // get current user from JWT
        Long userId = Long.valueOf(user.get("id").toString());

        Blog blog = new Blog();
        blog.setUserId(userId);
        blog.setTitle(blogRequest.getTitle());
        blog.setContent(blogRequest.getContent());
        blog.setTags(blogRequest.getTags());
        blog.setUpdatedAt(new Date());
        blog.setCreatedAt(new Date());
        blogService.insert(blog);
        Long blogId = blog.getId();
        blogService.addTagsToBlog(blog.getTags(), blogId);
        return RUtils.success();
    }

    //upload photos
    @PostMapping("/uploadImage")
    public R uploadImage(@RequestParam("file") MultipartFile file, @RequestParam Long blogId) {
        try {
            String url = ossService.uploadBlogImage(file);
            blogService.addURLToContent(blogId, url);
            return RUtils.success(url);
        } catch (Exception e) {
            return RUtils.Err(Renum.UNKNOWN_ERROR.getCode(), "Upload failed");
        }
    }

    //searchBlogs
    @GetMapping("/findBlogByUser")
    public R<List<Blog>> findBlogByUser(@RequestParam Long userId) {
        List<Blog> list = blogService.findByUserId(userId);
        return RUtils.success(list);
    }

    //editBlogs
    //编辑blogs
    @PutMapping("/editContent")
    public R editContent(@RequestBody BlogRequest blogRequest, @RequestParam Long blogId) {
        Blog blog = blogService.findById(blogId);
        blog.setContent(blogRequest.getContent());
        blog.setTitle(blogRequest.getTitle());
        blog.setUpdatedAt(new Date());
        blogService.editContent(blog);
        return RUtils.success();
    }

    //DeleteBlogs
    //删除blogs
    @DeleteMapping("/deleteBlog")
    @Transactional
    //
    public R deleteBlog(@RequestParam Long blogId) {
        Long fetchedUserId = blogService.findCreatorById(blogId);
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long userId = ((Number) claims.get("id")).longValue();
        if (!userId.equals(fetchedUserId)) {
            return RUtils.Err(Renum.UNKNOWN_ERROR.getCode(), "删除失败");
        }
        //删除所有评论和回复
        //TODO:
        List<Long> commentList = commentService.findByBlogId(blogId);
        if (commentList != null && commentList.size() > 0) {
            List<Reply> replies = replyService.findReplyByComments(commentList);
            if (replies != null && replies.size() > 0) {
                replyService.deleteReplyByBlogId(commentList);
            }
            commentService.deleteCommentByBlogId(blogId);
        }
        //删除Blog-Tag
//        Blog blog = blogService.findById(blogId);
//        List<Long> tags = blog.getTags();
        List<Long> tags = tagService.findTagsByBlogId(blogId);
        if (tags != null && tags.size() > 0) {
            tagService.deleteBlogTagPairs(blogId, tags);
        }
        //删除Blog-Like
        List<Long> likeIds = blogService.findLikeIdsByBlogId(blogId);
        if (likeIds != null && likeIds.size() > 0) {
            blogService.deleteBlogLikePairs(likeIds);
        }
        blogService.deleteBlog(blogId);
        return RUtils.success();
    }

    //checkBlogs
    //查看blogs
    @GetMapping("/checkBlog")
    public R<BlogInfoReturn> checkBlog(@RequestParam Long id) {
        BlogInfoReturn blog = blogService.checkInfoById(id);
        //setTags
        //add view count
        blogService.addViewCount(id);
        return RUtils.success(blog);
    }

    //TODO:check
    //addTags
    //添加tags
    @PostMapping("/addTag")
    public R addTag(@RequestBody List<Long> tags, @RequestParam Long id) {
        blogService.addTagsToBlog(tags, id);
        return RUtils.success();
    }

    //TODO:Check
    //showTags
    //显示tags
    // TODO:检查是否标签已经添加，显示未添加的标签
    @GetMapping("/showUnusedTag")
    public R<List<Tag>> showTag(@RequestParam Long id) {
        List<Tag> list = blogService.findUnusedTagsById(id);
        return RUtils.success(list);
    }

    @GetMapping("/showUsedTag")
    public R<List<Tag>> showUsedTag(@RequestParam Long id) {
        List<Tag> list = blogService.findUsedTagsById(id);
        return RUtils.success(list);
    }

    //searchBlogs
    //搜索blogs
    @GetMapping("/searchBlog")
    public R<List<BlogInfoReturn>> searchBlog(@RequestParam String key) {
        List<BlogInfoReturn> lists = blogService.searchBlog(key);
        if (lists.isEmpty()) {
            return RUtils.success("未查询到相关内容");
        }
        return RUtils.success(lists);
    }
    //sortBlogs

    //sortByTags

    //edit tags

    //list blogs
    @GetMapping("/listBlog")
    public R<List<BlogInfoReturn>> listBlog() {
        List<BlogInfoReturn> blog = blogService.listBlog();
        return RUtils.success(blog);
    }

    @GetMapping("/listBlogByPopularity")
    public R<List<BlogInfoReturn>> listBlogByPopularity() {
        List<BlogInfoReturn> blogs = blogService.listBlogByPopularity();
        return RUtils.success(blogs);
    }

    @GetMapping("/findMyBlog")
    public R<List<BlogInfoReturn>> findMyBlog() {
        List<BlogInfoReturn> blogs = blogService.listMyBlog();
        return RUtils.success(blogs);
    }

    @GetMapping("/findLikedBlog")
    public R<List<BlogInfoReturn>> findLikedBlog() {
        List<BlogInfoReturn> blogs = blogService.findLikedBlog();
        return RUtils.success(blogs);
    }

    @GetMapping("/findMyBlogByTimeAsc")
    public R<List<BlogInfoReturn>> findMyBlogByTimeAsc() {
        List<BlogInfoReturn> blogs = blogService.listMyBlogByTimeAsc();
        return RUtils.success(blogs);
    }

    @GetMapping("/findMyBlogByTimeDesc")
    public R<List<BlogInfoReturn>> findMyBlogByTimeDesc() {
        List<BlogInfoReturn> blogs = blogService.listMyBlog();
        return RUtils.success(blogs);
    }

    @GetMapping("/getUserBlogs")
    public R<List<BlogInfoReturn>> getUserBlogs(@RequestParam Long id) {
        List<BlogInfoReturn> blogs = blogService.getUserBlogs(id);
        return RUtils.success(blogs);
    }

    @DeleteMapping("/admin/deleteBlog")
    public R adminDeleteBlog(@RequestParam Long blogId) {
        List<Long> commentList = commentService.findByBlogId(blogId);
        if (commentList != null && commentList.size() > 0) {
            List<Reply> replies = replyService.findReplyByComments(commentList);
            if (replies != null && replies.size() > 0) {
                replyService.deleteReplyByBlogId(commentList);
            }
            commentService.deleteCommentByBlogId(blogId);
        }
        //删除Blog-Tag
//        Blog blog = blogService.findById(blogId);
//        List<Long> tags = blog.getTags();
        List<Long> tags = tagService.findTagsByBlogId(blogId);
        if (tags != null && tags.size() > 0) {
            tagService.deleteBlogTagPairs(blogId, tags);
        }
        //删除Blog-Like
        List<Long> likeIds = blogService.findLikeIdsByBlogId(blogId);
        if (likeIds != null && likeIds.size() > 0) {
            blogService.deleteBlogLikePairs(likeIds);
        }
        blogService.deleteBlog(blogId);
        return RUtils.success();
    }

    @GetMapping("/getAllBlogsPaginated")
    public R<Page<BlogInfoReturn>> getAllBlogsPaginated(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        if (page < 0) {
            page = 0;
        }
        // Ensure size is positive and within a reasonable range
        if (size <= 0) {
            size = 10; // Default size
        } else if (size > 50) { // Max size to prevent abuse
            size = 50;
        }
        org.example.DTO.Page<BlogInfoReturn> blogsPage = blogService.getAllBlogsPaginated(page, size);
        return RUtils.success(blogsPage);
    }

    @PostMapping("/addToBrowseHistory")
    public R addToBrowseHistory(Authentication authentication, @RequestParam Long blogId) {
        // 1. 從 Authentication 物件中獲取 Principal (當事人)
        Object principal = authentication.getPrincipal();

        // 2. 將 Principal 強制轉型為你的 SecurityUser
        if (principal instanceof SecurityUser) {
            SecurityUser currentUser = (SecurityUser) principal;

            // 3. 呼叫你自訂的 getId() 方法
            User user = currentUser.getUser();
            Long userId = user.getId();
            blogService.addToBrowseHistory(userId, blogId);
        }
        return RUtils.success();
    }
//    @GetMapping("/getBlogsByTag")
//    public R<List<BlogInfoReturn>> getBlogsByTag(@RequestParam Long tagId) {
//        List<BlogInfoReturn> list = blogService.getBlogsByTag(tagId);
//        return RUtils.success(list);
//    }
}
