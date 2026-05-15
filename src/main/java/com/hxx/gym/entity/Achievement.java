package com.hxx.gym.entity;

import lombok.Data;
import javax.persistence.*;
import java.util.Date;

@Data
@Entity
@Table(name = "achievement")
public class Achievement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "achievement_name")
    private String achievementName;
    
    private String description;
    
    // 成就类型：如训练、营养、连续打卡等
    private String type;
    
    // 解锁条件
    private String condition;
    
    // 图标路径
    private String icon;
    
    @Column(name = "create_time")
    private Date createTime;
    
    @Column(name = "update_time")
    private Date updateTime;
}