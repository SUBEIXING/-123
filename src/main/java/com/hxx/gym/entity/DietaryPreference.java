package com.hxx.gym.entity;

import lombok.Data;
import javax.persistence.*;
import java.util.Date;

@Data
@Entity
@Table(name = "dietary_preference")
public class DietaryPreference {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id")
    private Long userId;
    
    @Column(name = "taste_preference")
    private String tastePreference; // SWEET, SALTY, SOUR, SPICY, UMAMI, NEUTRAL
    
    @Column(name = "dietary_restrictions")
    private String dietaryRestrictions; // VEGAN, VEGETARIAN, PESCATARIAN, GLUTEN_FREE, DAIRY_FREE, NUT_FREE, NONE
    
    @Column(name = "favorite_foods")
    private String favoriteFoods;
    
    @Column(name = "disliked_foods")
    private String dislikedFoods;
    
    @Column(name = "meal_frequency")
    private Integer mealFrequency; // 每日餐数
    
    @Column(name = "snack_preference")
    private String snackPreference; // YES, NO, OCCASIONAL
    
    @Column(name = "create_time")
    private Date createTime;
    
    @Column(name = "update_time")
    private Date updateTime;
}