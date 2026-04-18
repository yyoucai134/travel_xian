package com.xian.travel.controller;

import com.xian.travel.common.ApiResponse;
import com.xian.travel.domain.CommunityPost;
import com.xian.travel.domain.Comment;
import com.xian.travel.dto.CommunityPostRequest;
import com.xian.travel.dto.CommentRequest;
import com.xian.travel.service.CommunityService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/community")
public class CommunityController {

    private final CommunityService communityService;

    public CommunityController(CommunityService communityService) {
        this.communityService = communityService;
    }

    @PostMapping("/posts")
    public ApiResponse<CommunityPost> createPost(@RequestBody CommunityPostRequest request, @RequestParam(value = "username", required = false) String usernameParam) {
        // 使用前端传递的username，如果没有则使用"anonymous"
        String username = usernameParam != null ? usernameParam : "anonymous";
        CommunityPost post = communityService.createPost(request, username);
        return ApiResponse.ok(post);
    }

    @GetMapping("/posts")
    public ApiResponse<List<CommunityPost>> getAllPosts() {
        List<CommunityPost> posts = communityService.getAllPosts();
        return ApiResponse.ok(posts);
    }

    @GetMapping("/posts/{id}")
    public ApiResponse<CommunityPost> getPostById(@PathVariable Long id) {
        CommunityPost post = communityService.getPostById(id);
        return post != null ? ApiResponse.ok(post) : ApiResponse.fail(404, "Post not found");
    }

    @PostMapping("/posts/{id}/like")
    public ApiResponse<Void> likePost(@PathVariable Long id, @RequestParam String username) {
        try {
            communityService.likePost(id, username);
            return ApiResponse.ok();
        } catch (Exception e) {
            return ApiResponse.fail(400, e.getMessage());
        }
    }

    @DeleteMapping("/posts/{id}/like")
    public ApiResponse<Void> unlikePost(@PathVariable Long id, @RequestParam String username) {
        try {
            communityService.unlikePost(id, username);
            return ApiResponse.ok();
        } catch (Exception e) {
            return ApiResponse.fail(400, e.getMessage());
        }
    }

    @GetMapping("/posts/{id}/like")
    public ApiResponse<Boolean> isLiked(@PathVariable Long id, @RequestParam String username) {
        boolean isLiked = communityService.isLiked(id, username);
        return ApiResponse.ok(isLiked);
    }

    @PostMapping("/posts/{id}/comments")
    public ApiResponse<Comment> addComment(@PathVariable Long id, @RequestBody CommentRequest request) {
        try {
            Comment comment = communityService.addComment(id, request);
            return ApiResponse.ok(comment);
        } catch (Exception e) {
            return ApiResponse.fail(400, e.getMessage());
        }
    }

    @GetMapping("/posts/{id}/comments")
    public ApiResponse<List<Comment>> getComments(@PathVariable Long id) {
        List<Comment> comments = communityService.getCommentsByPostId(id);
        return ApiResponse.ok(comments);
    }

    @PostMapping("/posts/{id}/collect")
    public ApiResponse<Void> collectPost(@PathVariable Long id, @RequestParam String username) {
        try {
            communityService.collectPost(id, username);
            return ApiResponse.ok();
        } catch (Exception e) {
            return ApiResponse.fail(400, e.getMessage());
        }
    }

    @DeleteMapping("/posts/{id}/collect")
    public ApiResponse<Void> uncollectPost(@PathVariable Long id, @RequestParam String username) {
        try {
            communityService.uncollectPost(id, username);
            return ApiResponse.ok();
        } catch (Exception e) {
            return ApiResponse.fail(400, e.getMessage());
        }
    }

    @GetMapping("/posts/{id}/collect")
    public ApiResponse<Boolean> isCollected(@PathVariable Long id, @RequestParam String username) {
        boolean isCollected = communityService.isCollected(id, username);
        return ApiResponse.ok(isCollected);
    }

    @GetMapping("/posts/collected")
    public ApiResponse<List<CommunityPost>> getCollectedPosts(@RequestParam String username) {
        List<CommunityPost> posts = communityService.getCollectedPosts(username);
        return ApiResponse.ok(posts);
    }

    @PostMapping("/posts/optimize")
    public ApiResponse<Map<String, String>> optimizePost(@RequestBody Map<String, String> request) {
        try {
            String content = request.get("content");
            if (content == null || content.isEmpty()) {
                return ApiResponse.fail(400, "内容不能为空");
            }
            String optimizedContent = communityService.optimizePostContent(content);
            return ApiResponse.ok(Map.of("optimizedContent", optimizedContent));
        } catch (Exception e) {
            return ApiResponse.fail(500, "优化贴文失败: " + e.getMessage());
        }
    }
}
