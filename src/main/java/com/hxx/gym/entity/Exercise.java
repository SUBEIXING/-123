package com.hxx.gym.entity;

import lombok.Data;
import javax.persistence.*;
import java.util.Date;

@Data
@Entity
@Table(name = "exercise")
public class Exercise {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String name;
    private String description;
    
    @Column(name = "video_url")
    private String videoUrl;
    
    @Column(name = "muscle_group")
    private String muscleGroup;
    
    private String difficulty;
    
    @Column(name = "create_time")
    private Date createTime;
}