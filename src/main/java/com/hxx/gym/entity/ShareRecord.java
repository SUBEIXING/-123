package com.hxx.gym.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

@Data
@Entity
@Table(name = "share_records")
public class ShareRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "share_type", nullable = false, length = 50)
    private String shareType; // TRAINING_RECORD, TRAINING_PLAN, ACHIEVEMENT

    @Column(name = "target_id", nullable = false)
    private Long targetId;

    @Column(name = "share_url", nullable = false, length = 500)
    private String shareUrl;

    @Column(name = "share_title", length = 200)
    private String shareTitle;

    @Column(name = "share_content", length = 500)
    private String shareContent;

    @Column(name = "platform", length = 50)
    private String platform; // WECHAT, WEIBO, QQ, OTHER

    @Column(name = "view_count")
    private Integer viewCount = 0;

    @Column(name = "like_count")
    private Integer likeCount = 0;

    @Column(name = "comment_count")
    private Integer commentCount = 0;

    @Column(name = "created_at")
    private Date createdAt;

    @Column(name = "updated_at")
    private Date updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = new Date();
        updatedAt = new Date();
        if (viewCount == null) viewCount = 0;
        if (likeCount == null) likeCount = 0;
        if (commentCount == null) commentCount = 0;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = new Date();
    }
}
