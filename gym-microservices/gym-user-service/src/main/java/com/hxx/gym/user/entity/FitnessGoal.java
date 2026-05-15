package com.hxx.gym.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("fitness_goal")
public class FitnessGoal {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String goalType;
    private Double targetWeight;
    private Double targetBodyFatRate;
    private Date startDate;
    private Date endDate;
    private Date createTime;
    private Date updateTime;
}
