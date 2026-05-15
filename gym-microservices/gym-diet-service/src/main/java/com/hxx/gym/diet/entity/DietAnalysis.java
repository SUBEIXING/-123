package com.hxx.gym.diet.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("diet_analysis")
public class DietAnalysis {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Date analysisDate;
    private Double totalCalories;
    private Double totalProtein;
    private Double totalCarbohydrate;
    private Double totalFat;
    private Double avgCaloriesPerDay;
    private Double proteinPercentage;
    private Double carbPercentage;
    private Double fatPercentage;
    private Integer mealCount;
    private String analysisResult;
    private String suggestions;
    private Date createTime;
}
