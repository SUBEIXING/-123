package com.hxx.gym.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("user_achievement")
public class UserAchievement {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long achievementId;
    private Date unlockTime;
    private Date createTime;
    private Date updateTime;
    private String achievementName;
    private String description;
    private String type;
    private String condition;
    private String icon;
}