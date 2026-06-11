package com.recoverai.service;

import com.recoverai.entity.SocialPost;
import com.recoverai.entity.User;
import com.recoverai.repository.SocialPostRepository;
import com.recoverai.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SocialPostService {

    @Autowired
    private SocialPostRepository socialPostRepository;

    @Autowired
    private UserRepository userRepository;

    public List<SocialPost> getAllPublicPosts() {
        return socialPostRepository.findByIsPublicTrueOrderByCreatedAtDesc();
    }

    public List<SocialPost> getPostsByCategory(SocialPost.Category category) {
        return socialPostRepository.findByCategoryOrderByCreatedAtDesc(category);
    }

    @Transactional
    public SocialPost createPost(Long authorId, SocialPost post) {
        User author = userRepository.findById(authorId)
                .orElseThrow(() -> new RuntimeException("Author not found"));
        post.setAuthor(author);
        return socialPostRepository.save(post);
    }

    @Transactional
    public void deletePost(Long postId) {
        socialPostRepository.deleteById(postId);
    }

    @Transactional
    public SocialPost addLike(Long postId) {
        SocialPost post = socialPostRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));
        post.setLikeCount(post.getLikeCount() + 1);
        return socialPostRepository.save(post);
    }
}
