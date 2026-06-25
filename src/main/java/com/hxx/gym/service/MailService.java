package com.hxx.gym.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class MailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username:noreply@fitness.com}")
    private String fromEmail;

    @Value("${spring.mail.host:}")
    private String mailHost;

    public void sendTrainingReminder(String toEmail, String subject, String message) {
        log.info("准备发送训练提醒邮件至: {}", toEmail);
        
        // 检查邮件配置
        if (!isMailConfigured()) {
            log.warn("邮件服务未配置，跳过发送");
            return;
        }

        try {
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setFrom(fromEmail);
            mail.setTo(toEmail);
            mail.setSubject(subject);
            mail.setText(message);
            
            mailSender.send(mail);
            log.info("训练提醒邮件发送成功: {}", toEmail);
        } catch (Exception e) {
            log.error("发送训练提醒邮件失败: {}", e.getMessage(), e);
        }
    }

    public void sendGoalAchievementNotification(String toEmail, String subject, String message) {
        log.info("准备发送目标达成通知邮件至: {}", toEmail);
        
        // 检查邮件配置
        if (!isMailConfigured()) {
            log.warn("邮件服务未配置，跳过发送");
            return;
        }

        try {
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setFrom(fromEmail);
            mail.setTo(toEmail);
            mail.setSubject(subject);
            mail.setText(message);
            
            mailSender.send(mail);
            log.info("目标达成通知邮件发送成功: {}", toEmail);
        } catch (Exception e) {
            log.error("发送目标达成通知邮件失败: {}", e.getMessage(), e);
        }
    }

    public void sendEmail(String toEmail, String subject, String message) {
        log.info("准备发送邮件至: {}, 主题: {}", toEmail, subject);
        
        // 检查邮件配置
        if (!isMailConfigured()) {
            log.warn("邮件服务未配置，跳过发送");
            return;
        }

        try {
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setFrom(fromEmail);
            mail.setTo(toEmail);
            mail.setSubject(subject);
            mail.setText(message);
            
            mailSender.send(mail);
            log.info("邮件发送成功: {}", toEmail);
        } catch (Exception e) {
            log.error("发送邮件失败: {}", e.getMessage(), e);
        }
    }
    
    /**
     * 检查邮件服务是否已配置
     */
    public boolean isMailConfigured() {
        // 检查邮件主机是否配置（排除示例值）
        if (mailHost == null || mailHost.isEmpty() || mailHost.equals("smtp.example.com")) {
            log.debug("邮件服务未配置: mailHost={}", mailHost);
            return false;
        }
        return true;
    }
}
