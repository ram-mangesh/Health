package com.recoverai.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "post_comments")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PostComment {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "post_id", nullable = false)
    private SocialPost post;
    
    @ManyToOne
    @JoinColumn(name = "author_id", nullable = false)
    private User author;
    
    @Column(length = 2000, nullable = false)
    private String content;
    
    private Boolean isAnonymous = false;
    
    private Integer likeCount = 0;
    
    @ManyToOne
    @JoinColumn(name = "parent_comment_id")
    private PostComment parentComment; // For nested replies
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}