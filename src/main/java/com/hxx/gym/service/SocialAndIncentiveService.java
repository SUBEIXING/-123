package com.hxx.gym.service;

import com.hxx.gym.entity.ShareRecord;
import com.hxx.gym.entity.TrainingRecord;
import com.hxx.gym.entity.TrainingPlan;
import com.hxx.gym.entity.UserAchievement;
import com.hxx.gym.repository.ShareRecordRepository;
import com.hxx.gym.repository.TrainingRecordRepository;
import com.hxx.gym.repository.TrainingPlanRepository;
import com.hxx.gym.repository.UserAchievementRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
public class SocialAndIncentiveService {

    @Autowired
    private ShareRecordRepository shareRecordRepository;

    @Autowired
    private TrainingRecordRepository trainingRecordRepository;

    @Autowired
    private TrainingPlanRepository trainingPlanRepository;

    @Autowired
    private UserAchievementRepository userAchievementRepository;

    /**
     * 分享训练记录
     */
    @Transactional
    public Map<String, Object> shareTrainingRecord(Long userId, Long recordId, String platform) {
        log.info("用户{}分享训练记录{}到平台{}", userId, recordId, platform);

        // 检查训练记录是否存在
        Optional<TrainingRecord> recordOpt = trainingRecordRepository.findById(recordId);
        if (recordOpt.isEmpty()) {
            log.error("训练记录{}不存在", recordId);
            throw new IllegalArgumentException("训练记录不存在");
        }

        TrainingRecord record = recordOpt.get();

        // 生成唯一分享URL
        String shareToken = UUID.randomUUID().toString();
        String shareUrl = generateShareUrl("record", shareToken);

        // 创建分享记录
        ShareRecord shareRecord = new ShareRecord();
        shareRecord.setUserId(userId);
        shareRecord.setShareType("TRAINING_RECORD");
        shareRecord.setTargetId(recordId);
        shareRecord.setShareUrl(shareUrl);
        shareRecord.setShareTitle(buildRecordShareTitle(record));
        shareRecord.setShareContent(buildRecordShareContent(record));
        shareRecord.setPlatform(platform != null ? platform : "OTHER");

        ShareRecord savedRecord = shareRecordRepository.save(shareRecord);
        log.info("训练记录分享成功，分享ID: {}", savedRecord.getId());

        // 返回分享信息
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("shareUrl", shareUrl);
        result.put("shareId", savedRecord.getId());
        result.put("title", savedRecord.getShareTitle());
        result.put("content", savedRecord.getShareContent());
        result.put("platform", savedRecord.getPlatform());

        return result;
    }

    /**
     * 分享训练计划
     */
    @Transactional
    public Map<String, Object> shareTrainingPlan(Long userId, Long planId, String platform) {
        log.info("用户{}分享训练计划{}到平台{}", userId, planId, platform);

        // 检查训练计划是否存在
        Optional<TrainingPlan> planOpt = trainingPlanRepository.findById(planId);
        if (planOpt.isEmpty()) {
            log.error("训练计划{}不存在", planId);
            throw new IllegalArgumentException("训练计划不存在");
        }

        TrainingPlan plan = planOpt.get();

        // 生成唯一分享URL
        String shareToken = UUID.randomUUID().toString();
        String shareUrl = generateShareUrl("plan", shareToken);

        // 创建分享记录
        ShareRecord shareRecord = new ShareRecord();
        shareRecord.setUserId(userId);
        shareRecord.setShareType("TRAINING_PLAN");
        shareRecord.setTargetId(planId);
        shareRecord.setShareUrl(shareUrl);
        shareRecord.setShareTitle(buildPlanShareTitle(plan));
        shareRecord.setShareContent(buildPlanShareContent(plan));
        shareRecord.setPlatform(platform != null ? platform : "OTHER");

        ShareRecord savedRecord = shareRecordRepository.save(shareRecord);
        log.info("训练计划分享成功，分享ID: {}", savedRecord.getId());

        // 返回分享信息
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("shareUrl", shareUrl);
        result.put("shareId", savedRecord.getId());
        result.put("title", savedRecord.getShareTitle());
        result.put("content", savedRecord.getShareContent());
        result.put("platform", savedRecord.getPlatform());

        return result;
    }

    /**
     * 分享成就
     */
    @Transactional
    public Map<String, Object> shareAchievement(Long userId, Long achievementId, String platform) {
        log.info("用户{}分享成就{}到平台{}", userId, achievementId, platform);

        // 检查成就是否存在
        Optional<UserAchievement> achievementOpt = userAchievementRepository.findById(achievementId);
        if (achievementOpt.isEmpty()) {
            log.error("成就{}不存在", achievementId);
            throw new IllegalArgumentException("成就不存在");
        }

        UserAchievement achievement = achievementOpt.get();

        // 生成唯一分享URL
        String shareToken = UUID.randomUUID().toString();
        String shareUrl = generateShareUrl("achievement", shareToken);

        // 创建分享记录
        ShareRecord shareRecord = new ShareRecord();
        shareRecord.setUserId(userId);
        shareRecord.setShareType("ACHIEVEMENT");
        shareRecord.setTargetId(achievementId);
        shareRecord.setShareUrl(shareUrl);
        shareRecord.setShareTitle(buildAchievementShareTitle(achievement));
        shareRecord.setShareContent(buildAchievementShareContent(achievement));
        shareRecord.setPlatform(platform != null ? platform : "OTHER");

        ShareRecord savedRecord = shareRecordRepository.save(shareRecord);
        log.info("成就分享成功，分享ID: {}", savedRecord.getId());

        // 返回分享信息
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("shareUrl", shareUrl);
        result.put("shareId", savedRecord.getId());
        result.put("title", savedRecord.getShareTitle());
        result.put("content", savedRecord.getShareContent());
        result.put("platform", savedRecord.getPlatform());

        return result;
    }

    /**
     * 获取分享详情（用于分享链接访问）
     */
    @Transactional
    public Map<String, Object> getShareDetail(String shareUrl) {
        log.info("获取分享详情: {}", shareUrl);

        ShareRecord shareRecord = shareRecordRepository.findByShareUrl(shareUrl);
        if (shareRecord == null) {
            log.warn("分享链接不存在: {}", shareUrl);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "分享链接不存在或已过期");
            return result;
        }

        // 增加浏览次数
        shareRecordRepository.incrementViewCount(shareUrl);

        // 构建返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("shareId", shareRecord.getId());
        result.put("shareType", shareRecord.getShareType());
        result.put("targetId", shareRecord.getTargetId());
        result.put("title", shareRecord.getShareTitle());
        result.put("content", shareRecord.getShareContent());
        result.put("viewCount", shareRecord.getViewCount() + 1);
        result.put("likeCount", shareRecord.getLikeCount());
        result.put("commentCount", shareRecord.getCommentCount());
        result.put("createdAt", shareRecord.getCreatedAt());

        return result;
    }

    /**
     * 点赞分享
     */
    @Transactional
    public void likeShare(Long shareId) {
        log.info("点赞分享: {}", shareId);

        if (!shareRecordRepository.existsById(shareId)) {
            throw new IllegalArgumentException("分享记录不存在");
        }

        shareRecordRepository.incrementLikeCount(shareId);
        log.info("点赞成功");
    }

    /**
     * 获取用户分享列表
     */
    public List<ShareRecord> getUserShares(Long userId) {
        return shareRecordRepository.findByUserId(userId);
    }

    /**
     * 生成分享URL
     */
    private String generateShareUrl(String type, String token) {
        // 使用相对路径，便于部署在不同域名下
        return "/share/" + type + "/" + token;
    }

    /**
     * 构建训练记录分享标题
     */
    private String buildRecordShareTitle(TrainingRecord record) {
        return "完成训练 | " + record.getExerciseName();
    }

    /**
     * 构建训练记录分享内容
     */
    private String buildRecordShareContent(TrainingRecord record) {
        StringBuilder content = new StringBuilder();
        content.append("完成了 ").append(record.getExerciseName()).append(" 训练\n");
        if (record.getDuration() != null) {
            content.append("时长: ").append(record.getDuration()).append("分钟\n");
        }
        if (record.getCaloriesBurned() != null) {
            content.append("消耗: ").append(record.getCaloriesBurned()).append("卡路里\n");
        }
        if (record.getWeight() != null) {
            content.append("重量: ").append(record.getWeight()).append("kg\n");
        }
        content.append("快来一起运动吧！");
        return content.toString();
    }

    /**
     * 构建训练计划分享标题
     */
    private String buildPlanShareTitle(TrainingPlan plan) {
        return "训练计划 | " + plan.getPlanName();
    }

    /**
     * 构建训练计划分享内容
     */
    private String buildPlanShareContent(TrainingPlan plan) {
        StringBuilder content = new StringBuilder();
        content.append("分享训练计划: ").append(plan.getPlanName()).append("\n");
        if (plan.getFrequency() != null) {
            content.append("训练频率: ").append(plan.getFrequency()).append("\n");
        }
        if (plan.getDescription() != null) {
            String desc = plan.getDescription();
            // 限制长度
            if (desc.length() > 100) {
                desc = desc.substring(0, 100) + "...";
            }
            content.append("简介: ").append(desc);
        }
        return content.toString();
    }

    /**
     * 构建成就分享标题
     */
    private String buildAchievementShareTitle(UserAchievement achievement) {
        return "获得成就 | " + (achievement.getAchievement() != null ? achievement.getAchievement().getAchievementName() : "未知成就");
    }

    /**
     * 构建成就分享内容
     */
    private String buildAchievementShareContent(UserAchievement achievement) {
        StringBuilder content = new StringBuilder();
        content.append("解锁成就: ");
        if (achievement.getAchievement() != null) {
            content.append(achievement.getAchievement().getAchievementName()).append("\n");
            if (achievement.getAchievement().getDescription() != null) {
                content.append(achievement.getAchievement().getDescription()).append("\n");
            }
        }
        content.append("继续加油，挑战更多成就！");
        return content.toString();
    }
}
