package com.xian.travel.controller;

import com.xian.travel.common.ApiResponse;
import com.xian.travel.domain.CommunityPost;
import com.xian.travel.service.CommunityService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final CommunityService communityService;

    public UserController(CommunityService communityService) {
        this.communityService = communityService;
    }

    /**
     * 获取用户发布的帖子
     */
    @GetMapping("/posts")
    public ApiResponse<List<CommunityPost>> getMyPosts(@RequestParam String username) {
        try {
            List<CommunityPost> posts = communityService.getPostsByAuthor(username);
            return ApiResponse.ok(posts);
        } catch (Exception e) {
            return ApiResponse.fail(500, "获取我的帖子失败: " + e.getMessage());
        }
    }

    /**
     * 获取用户收藏的帖子
     */
    @GetMapping("/collections")
    public ApiResponse<List<CommunityPost>> getMyCollections(@RequestParam String username) {
        try {
            List<CommunityPost> posts = communityService.getCollectedPosts(username);
            return ApiResponse.ok(posts);
        } catch (Exception e) {
            return ApiResponse.fail(500, "获取我的收藏失败: " + e.getMessage());
        }
    }

    /**
     * 删除用户发布的帖子
     */
    @DeleteMapping("/posts/{id}")
    public ApiResponse<Void> deletePost(@PathVariable Long id, @RequestParam String username) {
        try {
            communityService.deletePost(id, username);
            return ApiResponse.ok();
        } catch (Exception e) {
            return ApiResponse.fail(400, e.getMessage());
        }
    }

    /**
     * 取消收藏
     */
    @DeleteMapping("/collections/{id}")
    public ApiResponse<Void> removeCollection(@PathVariable Long id, @RequestParam String username) {
        try {
            communityService.uncollectPost(id, username);
            return ApiResponse.ok();
        } catch (Exception e) {
            return ApiResponse.fail(400, e.getMessage());
        }
    }
}
