package com.hxx.gym.repository;

import com.hxx.gym.entity.ShareRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ShareRecordRepository extends JpaRepository<ShareRecord, Long> {
    
    List<ShareRecord> findByUserId(Long userId);
    
    List<ShareRecord> findByShareType(String shareType);
    
    ShareRecord findByShareUrl(String shareUrl);
    
    @Modifying
    @Query("UPDATE ShareRecord s SET s.viewCount = s.viewCount + 1 WHERE s.shareUrl = :url")
    void incrementViewCount(@Param("url") String shareUrl);
    
    @Modifying
    @Query("UPDATE ShareRecord s SET s.likeCount = s.likeCount + 1 WHERE s.id = :id")
    void incrementLikeCount(@Param("id") Long id);
    
    @Modifying
    @Query("UPDATE ShareRecord s SET s.commentCount = s.commentCount + 1 WHERE s.id = :id")
    void incrementCommentCount(@Param("id") Long id);
}
