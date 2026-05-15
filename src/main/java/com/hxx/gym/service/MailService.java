package com.hxx.gym.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class MailService {
    
    @Autowired
    private JavaMailSender mailSender;
    
    // 发送简单邮件
    public void sendSimpleEmail(String to, String subject, String text) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);
        message.setFrom("noreply@fitness.com");
        mailSender.send(message);
    }
    
    // 发送训练提醒邮件
    public void sendTrainingReminder(String to, String username, String trainingPlanName) {
        String subject = "训练提醒 - 个性化健身计划";  
        String text = "亲爱的 " + username + ":\n\n" +
                "您的训练计划 \"" + trainingPlanName + "\" 即将开始，记得按时完成训练哦！\n\n" +
                "祝您训练愉快！\n" +
                "健身系统团队";
        sendSimpleEmail(to, subject, text);
    }
    
    // 发送目标达成通知
    public void sendGoalAchievementNotification(String to, String username, String goalType) {
        String subject = "目标达成 - 恭喜您！";  
        String text = "亲爱的 " + username + ":\n\n" +
                "恭喜您达成了 " + goalType + " 目标！\n\n" +
                "您的努力和坚持得到了回报，继续保持！\n\n" +
                "健身系统团队";
        sendSimpleEmail(to, subject, text);
    }
}