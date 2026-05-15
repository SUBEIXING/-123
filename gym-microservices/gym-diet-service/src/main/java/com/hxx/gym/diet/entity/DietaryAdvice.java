package com.hxx.gym.diet.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("dietary_advice")
public class DietaryAdvice {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String goalType;
    private String trainingPlan;
    private String preference;
    private Integer dailyCalories;
    private Double proteinIntake;
    private Double carbohydrateIntake;
    private Double fatIntake;
    private String adviceContent;
    private Date createTime;
    private Date updateTime;
}
