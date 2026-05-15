package com.hxx.gym.diet.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("diet_preference")
public class DietPreference {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String dietType;
    private String cuisinePreference;
    private String allergies;
    private String dislikeFoods;
    private Boolean isVegetarian;
    private Integer mealsPerDay;
    private String snacksPreference;
    private String hydrationGoal;
    private String notes;
    private Date createTime;
    private Date updateTime;
}
