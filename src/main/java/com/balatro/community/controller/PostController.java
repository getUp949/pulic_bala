package com.balatro.community.controller;

import com.balatro.community.annotation.LoginRequired;
import com.balatro.community.dto.PostRequest;
import com.balatro.community.dto.PostResponse;
import com.balatro.community.dto.CommentResponse;
import com.balatro.community.entity.Post;
import com.balatro.community.entity.User;
import com.balatro.community.entity.Comment;
import com.balatro.community.entity.PostTag;
import com.balatro.community.service.PostService;
import com.balatro.community.service.UserService;
import com.balatro.community.service.CommentService;
import com.balatro.community.service.PostTagService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.http.ResponseEntity;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 帖子控制器
 */
@RestController
@RequestMapping("/posts")
@CrossOrigin(origins = "*")
public class PostController {
    
    @Autowired
    private PostService postService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private CommentService commentService;
    
    @Autowired
    private PostTagService postTagService;

    /**
     * 为PostResponse添加评论数据的辅助方法
     */
    private void addCommentsToPostResponse(PostResponse response, int commentPage, int commentSize) {
        try {
            // 获取帖子的评论数据（只获取顶级评论，按时间倒序）
            Page<Comment> commentsPage = commentService.getTopCommentsByPost(response.getId(), commentPage, commentSize);
            List<CommentResponse> commentResponses = commentsPage.getRecords().stream()
                    .map(CommentResponse::new)
                    .collect(Collectors.toList());
            
            // 为每个顶级评论获取其回复
            for (CommentResponse commentResponse : commentResponses) {
                List<Comment> replies = commentService.getRepliesByParent(commentResponse.getId());
                List<CommentResponse> replyResponses = replies.stream()
                        .map(CommentResponse::new)
                        .collect(Collectors.toList());
                commentResponse.setReplies(replyResponses);
            }
            
            response.setComments(commentResponses);
        } catch (Exception e) {
            // 如果获取评论失败，设置为空列表
            response.setComments(new ArrayList<>());
        }
    }

    /*//路径注册情况
    @Autowired
    private RequestMappingHandlerMapping handlerMapping;

    @EventListener
    public void printMappings(ApplicationReadyEvent event) {
        handlerMapping.getHandlerMethods().forEach((k,v) -> System.out.println(k + " : " + v));
    }
*/
    @GetMapping("/test")
    public String test() {
        return "ok";
    }

    /**
     * 创建帖子
     */
    @PostMapping
    @LoginRequired(description = "创建帖子需要登录")
    public ResponseEntity<?> createPost(@Valid @RequestBody PostRequest postRequest, 
                                      HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            User user = userService.findById(userId);
            if (user == null) {
                throw new RuntimeException("用户不存在");
            }
            
            Post post = postService.createPost(
                postRequest.getTitle(),
                postRequest.getContent(),
                postRequest.getCategory(),
                user.getId()
            );
            
            PostResponse response = new PostResponse(post);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
    /**
     * 获取帖子详情（包含评论）
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getPost(@PathVariable Long id,
                                   @RequestParam(defaultValue = "0") int commentPage,
                                   @RequestParam(defaultValue = "20") int commentSize) {
        try {
            Post post = postService.getPostById(id);
            PostResponse response = new PostResponse(post);
            
            // 使用辅助方法添加评论数据
            addCommentsToPostResponse(response, commentPage, commentSize);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 更新帖子
     */
    @PutMapping("/{id}")
    @LoginRequired(description = "更新帖子需要登录")
    public ResponseEntity<?> updatePost(@PathVariable Long id, 
                                      @Valid @RequestBody PostRequest postRequest,
                                      HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            User user = userService.findById(userId);
            if (user == null) {
                throw new RuntimeException("用户不存在");
            }
            
            Post post = postService.getById(id);
            if (post == null) {
                throw new RuntimeException("帖子不存在");
            }
            
            // 检查权限
            if (!post.getAuthorId().equals(user.getId())) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "无权限修改此帖子");
                return ResponseEntity.badRequest().body(error);
            }
            
            Post updatedPost = postService.updatePost(id, postRequest.getTitle(), 
                    postRequest.getContent(), postRequest.getCategory());
            PostResponse response = new PostResponse(updatedPost);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 删除帖子
     */
    @DeleteMapping("/{id}")
    @LoginRequired(description = "删除帖子需要登录")
    public ResponseEntity<?> deletePost(@PathVariable Long id, HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            User user = userService.findById(userId);
            if (user == null) {
                throw new RuntimeException("用户不存在");
            }
            
            Post post = postService.getById(id);
            if (post == null) {
                throw new RuntimeException("帖子不存在");
            }
            
            // 检查权限
            if (!post.getAuthorId().equals(user.getId())) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "无权限删除此帖子");
                return ResponseEntity.badRequest().body(error);
            }
            
            postService.deletePost(id);
            Map<String, String> success = new HashMap<>();
            success.put("message", "帖子删除成功");
            return ResponseEntity.ok(success);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 获取所有帖子（分页）
     */
    @GetMapping
    public ResponseEntity<?> getAllPosts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "false") boolean includeComments,
            @RequestParam(defaultValue = "0") int commentPage,
            @RequestParam(defaultValue = "5") int commentSize) {
        
        try {
            Page<Post> posts;
            if ("voteScore".equals(sortBy)) {
                posts = postService.getHotPosts(page, size);
            } else {
                posts = postService.getAllPosts(page, size);
            }
            List<PostResponse> responses = posts.getRecords().stream()
                    .map(PostResponse::new)
                    .collect(Collectors.toList());
            
            // 如果需要包含评论数据
            if (includeComments) {
                for (PostResponse response : responses) {
                    addCommentsToPostResponse(response, commentPage, commentSize);
                }
            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("content", responses);
            result.put("totalElements", posts.getTotal());
            result.put("totalPages", posts.getPages());
            result.put("currentPage", posts.getCurrent());
            result.put("size", posts.getSize());
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 根据分类获取帖子
     */
    @GetMapping("/category/{category}")
    public ResponseEntity<?> getPostsByCategory(
            @PathVariable String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "false") boolean includeComments,
            @RequestParam(defaultValue = "0") int commentPage,
            @RequestParam(defaultValue = "5") int commentSize) {
        
        try {
            Page<Post> posts = postService.getPostsByCategory(category, page, size);
            List<PostResponse> responses = posts.getRecords().stream()
                    .map(PostResponse::new)
                    .collect(Collectors.toList());
            
            // 如果需要包含评论数据
            if (includeComments) {
                for (PostResponse response : responses) {
                    addCommentsToPostResponse(response, commentPage, commentSize);
                }
            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("content", responses);
            result.put("totalElements", posts.getTotal());
            result.put("totalPages", posts.getPages());
            result.put("currentPage", posts.getCurrent());
            result.put("size", posts.getSize());
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 搜索帖子
     */
    @GetMapping("/search")
    public ResponseEntity<?> searchPosts(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "false") boolean includeComments,
            @RequestParam(defaultValue = "0") int commentPage,
            @RequestParam(defaultValue = "5") int commentSize) {
        
        try {
            Page<Post> posts = postService.searchPosts(keyword, page, size);
            List<PostResponse> responses = posts.getRecords().stream()
                    .map(PostResponse::new)
                    .collect(Collectors.toList());
            
            // 如果需要包含评论数据
            if (includeComments) {
                for (PostResponse response : responses) {
                    addCommentsToPostResponse(response, commentPage, commentSize);
                }
            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("content", responses);
            result.put("totalElements", posts.getTotal());
            result.put("totalPages", posts.getPages());
            result.put("currentPage", posts.getCurrent());
            result.put("size", posts.getSize());
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 获取热门帖子
     */
    @GetMapping("/popular")
    public ResponseEntity<?> getPopularPosts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "false") boolean includeComments,
            @RequestParam(defaultValue = "0") int commentPage,
            @RequestParam(defaultValue = "5") int commentSize) {
        
        try {
            Page<Post> posts = postService.getPopularPosts(0, page, size);
            List<PostResponse> responses = posts.getRecords().stream()
                    .map(PostResponse::new)
                    .collect(Collectors.toList());
            
            // 如果需要包含评论数据
            if (includeComments) {
                for (PostResponse response : responses) {
                    addCommentsToPostResponse(response, commentPage, commentSize);
                }
            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("content", responses);
            result.put("totalElements", posts.getTotal());
            result.put("totalPages", posts.getPages());
            result.put("currentPage", posts.getCurrent());
            result.put("size", posts.getSize());
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 获取置顶帖子
     */
    @GetMapping("/pinned")
    public ResponseEntity<?> getPinnedPosts(
            @RequestParam(defaultValue = "false") boolean includeComments,
            @RequestParam(defaultValue = "0") int commentPage,
            @RequestParam(defaultValue = "5") int commentSize) {
        try {
            List<Post> posts = postService.getPinnedPosts();
            List<PostResponse> responses = posts.stream()
                    .map(PostResponse::new)
                    .collect(Collectors.toList());
            
            // 如果需要包含评论数据
            if (includeComments) {
                for (PostResponse response : responses) {
                    addCommentsToPostResponse(response, commentPage, commentSize);
                }
            }
            
            return ResponseEntity.ok(responses);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 置顶/取消置顶帖子
     */
    @PostMapping("/{id}/pin")
    @LoginRequired(admin = true, description = "置顶帖子需要管理员权限")
    public ResponseEntity<?> togglePinPost(@PathVariable Long id, HttpServletRequest request) {
        try {
            // 这里可以添加管理员权限检查
            // 暂时允许所有用户操作
            
            postService.togglePin(id);
            Post post = postService.getById(id);
            PostResponse response = new PostResponse(post);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    // ==================== 标签相关接口 ====================
    
    /**
     * 获取所有标签
     */
    @GetMapping("/tags")
    public ResponseEntity<?> getAllTags() {
        try {
            List<String> tags = postTagService.getAllTagNames();
            return ResponseEntity.ok(tags);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 获取热门标签
     */
    @GetMapping("/tags/popular")
    public ResponseEntity<?> getPopularTags(@RequestParam(defaultValue = "10") int limit) {
        try {
            List<Map<String, Object>> tagData = postTagService.getPopularTags(limit);
            List<String> tags = tagData.stream()
                    .map(tag -> (String) tag.get("tagName"))
                    .collect(Collectors.toList());
            return ResponseEntity.ok(tags);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 根据标签获取帖子
     */
    @GetMapping("/tags/{tagName}")
    public ResponseEntity<?> getPostsByTag(
            @PathVariable String tagName,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "false") boolean includeComments,
            @RequestParam(defaultValue = "0") int commentPage,
            @RequestParam(defaultValue = "5") int commentSize) {
        
        try {
            Page<Post> posts = postService.getPostsByTag(tagName, page, size);
            List<PostResponse> responses = posts.getRecords().stream()
                    .map(PostResponse::new)
                    .collect(Collectors.toList());
            
            // 如果需要包含评论数据
            if (includeComments) {
                for (PostResponse response : responses) {
                    addCommentsToPostResponse(response, commentPage, commentSize);
                }
            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("content", responses);
            result.put("totalElements", posts.getTotal());
            result.put("totalPages", posts.getPages());
            result.put("currentPage", posts.getCurrent());
            result.put("size", posts.getSize());
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 根据多个标签获取帖子（交集）
     */
    @GetMapping("/tags/search")
    public ResponseEntity<?> getPostsByTags(
            @RequestParam List<String> tags,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "false") boolean includeComments,
            @RequestParam(defaultValue = "0") int commentPage,
            @RequestParam(defaultValue = "5") int commentSize) {
        
        try {
            Page<Post> posts = postService.getPostsByTags(tags, page, size);
            List<PostResponse> responses = posts.getRecords().stream()
                    .map(PostResponse::new)
                    .collect(Collectors.toList());
            
            // 如果需要包含评论数据
            if (includeComments) {
                for (PostResponse response : responses) {
                    addCommentsToPostResponse(response, commentPage, commentSize);
                }
            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("content", responses);
            result.put("totalElements", posts.getTotal());
            result.put("totalPages", posts.getPages());
            result.put("currentPage", posts.getCurrent());
            result.put("size", posts.getSize());
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 为帖子添加标签
     */
    @PostMapping("/{id}/tags")
    @LoginRequired(description = "添加标签需要登录")
    public ResponseEntity<?> addTagsToPost(@PathVariable Long id, 
                                         @RequestBody List<String> tagNames,
                                         HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            User user = userService.findById(userId);
            if (user == null) {
                throw new RuntimeException("用户不存在");
            }
            
            Post post = postService.getById(id);
            if (post == null) {
                throw new RuntimeException("帖子不存在");
            }
            
            // 检查权限
            if (!post.getAuthorId().equals(user.getId())) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "无权限为此帖子添加标签");
                return ResponseEntity.badRequest().body(error);
            }
            
            postTagService.addTagsToPost(id, tagNames);
            Map<String, String> success = new HashMap<>();
            success.put("message", "标签添加成功");
            return ResponseEntity.ok(success);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 删除帖子的标签
     */
    @DeleteMapping("/{id}/tags")
    @LoginRequired(description = "删除标签需要登录")
    public ResponseEntity<?> removeTagsFromPost(@PathVariable Long id, 
                                              @RequestBody List<String> tagNames,
                                              HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            User user = userService.findById(userId);
            if (user == null) {
                throw new RuntimeException("用户不存在");
            }
            
            Post post = postService.getById(id);
            if (post == null) {
                throw new RuntimeException("帖子不存在");
            }
            
            // 检查权限
            if (!post.getAuthorId().equals(user.getId())) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "无权限删除此帖子的标签");
                return ResponseEntity.badRequest().body(error);
            }
            
            for (String tagName : tagNames) {
                postTagService.removeTag(id, tagName);
            }
            Map<String, String> success = new HashMap<>();
            success.put("message", "标签删除成功");
            return ResponseEntity.ok(success);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 获取帖子的标签
     */
    @GetMapping("/{id}/tags")
    public ResponseEntity<?> getPostTags(@PathVariable Long id) {
        try {
            List<PostTag> postTags = postTagService.getTagsByPostId(id);
            List<String> tags = postTags.stream()
                    .map(PostTag::getTagName)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(tags);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}


