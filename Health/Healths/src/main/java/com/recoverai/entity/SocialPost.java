package com.recoverai.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "social_posts")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SocialPost {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "author_id", nullable = false)
    private User author;
    
    @Column(length = 5000, nullable = false)
    private String content;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PostType postType;
    
    @Enumerated(EnumType.STRING)
    private Category category;
    
    private Boolean isAnonymous = false;
    
    private Boolean isPublic = true; // false = private support group only
    
    @ElementCollection
    @CollectionTable(name = "post_tags", joinColumns = @JoinColumn(name = "post_id"))
    @Column(name = "tag")
    private Set<String> tags = new HashSet<>();
    
    // Media
    @ElementCollection
    @CollectionTable(name = "post_images", joinColumns = @JoinColumn(name = "post_id"))
    @Column(name = "image_url")
    private Set<String> imageUrls = new HashSet<>();
    
    // Engagement
    private Integer likeCount = 0;
    
    private Integer commentCount = 0;
    
    private Integer shareCount = 0;
    
    // Moderation
    @Enumerated(EnumType.STRING)
    private ModerationStatus moderationStatus = ModerationStatus.PENDING;
    
    private Boolean isFlagged = false;
    
    private String flagReason;
    
    // AI sentiment
    @Enumerated(EnumType.STRING)
    private SentimentType sentimentType;
    
    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL)
    private Set<PostComment> comments = new HashSet<>();
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    private LocalDateTime updatedAt;
    
    public enum PostType {
        STORY,
        QUESTION,
        TIP,
        MILESTONE,
        SUPPORT_REQUEST,
        GRATITUDE,
        CHALLENGE
    }
    
    public enum Category {
        RECOVERY_JOURNEY,
        EMOTIONAL_SUPPORT,
        PRACTICAL_TIPS,
        CELEBRATION,
        COPING_STRATEGIES,
        MEDICAL_QUESTIONS,
        CAREGIVER_SUPPORT,
        MOTIVATION
    }
    
    public enum ModerationStatus {
        PENDING,
        APPROVED,
        REJECTED,
        FLAGGED
    }
    
    public enum SentimentType {
        POSITIVE,
        NEUTRAL,
        NEGATIVE,
        SEEKING_HELP
    }
}