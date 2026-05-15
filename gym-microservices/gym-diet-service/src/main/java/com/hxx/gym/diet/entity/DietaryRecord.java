package com.hxx.gym.diet.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("dietary_record")
public class DietaryRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Date recordDate;
    private String mealType;
    private String foodName;
    private Double calories;
    private Double protein;
    private Double carbohydrate;
    private Double fat;
    private Double servings;
    private String notes;
    private Date createTime;
    private Date updateTime;
}
