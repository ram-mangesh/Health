package com.recoverai.repository;

import com.recoverai.entity.SocialPost;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SocialPostRepository extends JpaRepository<SocialPost, Long> {
    List<SocialPost> findByIsPublicTrueOrderByCreatedAtDesc();
    List<SocialPost> findByCategoryOrderByCreatedAtDesc(SocialPost.Category category);
    List<SocialPost> findByAuthorId(Long authorId);
    List<SocialPost> findByTagsInOrderByCreatedAtDesc(List<String> tags);
}
