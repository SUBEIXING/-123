package com.hxx.gym.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("nutrition_plan")
public class NutritionPlan {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String planName;
    private String planDescription;
    private String goalType;
    private Integer dailyCalories;
    private Double proteinIntake;
    private Double carbohydrateIntake;
    private Double fatIntake;
    private Date startDate;
    private Date endDate;
    private String status;
    private String approvalStatus;
    private Date createTime;
    private Date updateTime;
}