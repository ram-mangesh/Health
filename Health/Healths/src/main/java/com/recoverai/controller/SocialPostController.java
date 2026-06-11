package com.recoverai.controller;

import com.recoverai.entity.SocialPost;
import com.recoverai.service.SocialPostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/community")
@CrossOrigin(origins = "*")
public class SocialPostController {

    @Autowired
    private SocialPostService socialPostService;

    @GetMapping("/posts")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<SocialPost>> getPublicPosts() {
        return ResponseEntity.ok(socialPostService.getAllPublicPosts());
    }

    @GetMapping("/posts/category/{category}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<SocialPost>> getPostsByCategory(@PathVariable SocialPost.Category category) {
        return ResponseEntity.ok(socialPostService.getPostsByCategory(category));
    }

    @PostMapping("/posts")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<SocialPost> createPost(@RequestParam Long userId, @RequestBody SocialPost post) {
        return ResponseEntity.ok(socialPostService.createPost(userId, post));
    }

    @PostMapping("/posts/{postId}/like")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<SocialPost> likePost(@PathVariable Long postId) {
        return ResponseEntity.ok(socialPostService.addLike(postId));
    }

    @DeleteMapping("/posts/{postId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> deletePost(@PathVariable Long postId) {
        socialPostService.deletePost(postId);
        return ResponseEntity.noContent().build();
    }
}
