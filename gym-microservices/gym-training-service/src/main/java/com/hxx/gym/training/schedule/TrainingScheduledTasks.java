package com.hxx.gym.training.schedule;

import com.hxx.gym.training.entity.TrainingRecord;
import com.hxx.gym.training.mapper.TrainingRecordMapper;
import com.hxx.gym.training.mapper.UserMapper;
import com.hxx.gym.training.entity.User;
import com.hxx.gym.training.service.TrainingAnalysisService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Component
public class TrainingScheduledTasks {
    private static final Logger log = LoggerFactory.getLogger(TrainingScheduledTasks.class);

    @Autowired
    private TrainingAnalysisService trainingAnalysisService;

    @Autowired
    private TrainingRecordMapper trainingRecordMapper;

    @Autowired
    private UserMapper userMapper;

    @Scheduled(cron = "${scheduling.training.analysis-cron}")
    public void autoGenerateTrainingAnalysis() {
        log.info("Starting auto training analysis...");
        List<User> users = userMapper.selectList(null);
        Calendar cal = Calendar.getInstance();
        Date endDate = cal.getTime();
        cal.add(Calendar.DAY_OF_MONTH, -7);
        Date startDate = cal.getTime();

        for (User user : users) {
            try {
                trainingAnalysisService.analyzeTraining(user.getId().longValue(), startDate, endDate);
            } catch (Exception e) {
                log.error("Failed to analyze training for user {}", user.getId(), e);
            }
        }
        log.info("Auto training analysis completed for {} users", users.size());
    }

    @Scheduled(cron = "${scheduling.training.streak-check-cron}")
    public void checkTrainingStreaks() {
        log.info("Starting training streak check...");
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, -1);
        Date yesterday = cal.getTime();

        List<User> users = userMapper.selectList(null);
        for (User user : users) {
            List<TrainingRecord> records = trainingRecordMapper.findByUserIdAndDate(
                    user.getId().longValue(), new java.text.SimpleDateFormat("yyyy-MM-dd").format(yesterday));
            if (records.isEmpty()) {
                log.debug("User {} has no training record for yesterday, streak may be broken", user.getId());
            }
        }
        log.info("Training streak check completed");
    }
}
