package com.hxx.gym.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("nutrition_plan_detail")
public class NutritionPlanDetail {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long planId;
    private Integer dayOfWeek; // 1-7，周一到周日
    private String mealType; // BREAKFAST, LUNCH, DINNER, SNACK
    private String foodSuggestions;
    private Double calories;
    private Double protein;
    private Double carbohydrate;
    private Double fat;
    private String notes;
    private Date createTime;
    private Date updateTime;
}