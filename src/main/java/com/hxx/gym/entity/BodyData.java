package com.hxx.gym.entity;

import lombok.Data;
import javax.persistence.*;
import java.util.Date;

@Data
@Entity
@Table(name = "body_data")
public class BodyData {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id")
    private Long userId;
    
    private Double height;
    private Double weight;
    private Integer age;
    private String gender;
    
    @Column(name = "body_fat_rate")
    private Double bodyFatRate;
    
    @Column(name = "muscle_mass")
    private Double muscleMass;
    
    @Column(name = "waist_circumference")
    private Double waistCircumference;
    
    @Column(name = "hip_circumference")
    private Double hipCircumference;
    
    @Column(name = "chest_circumference")
    private Double chestCircumference;
    
    private Integer heartRate;
    
    @Column(name = "bone_mass")
    private Double boneMass;
    
    @Column(name = "basal_metabolic_rate")
    private Integer basalMetabolicRate;
    
    @Column(name = "create_time")
    private Date createTime;
    
    @Column(name = "update_time")
    private Date updateTime;
}