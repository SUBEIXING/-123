package com.hxx.gym.entity;

import lombok.Data;
import javax.persistence.*;
import java.util.Date;

@Data
@Entity
@Table(name = "user")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)    private String username;
    private String password;
    @Column(unique = true, nullable = false)    private String email;
    private String phone;
    private String role;
    
    @Column(name = "create_time")
    private Date createTime;
    
    @Column(name = "update_time")
    private Date updateTime;
    
    // 关联的教练ID
    @Column(name = "trainer_id")
    private Long trainerId;
    
    // 教练申请状态：PENDING(待审核), APPROVED(已批准), REJECTED(已拒绝)
    @Column(name = "coach_application_status")
    private String coachApplicationStatus;
    
    // 教练申请时间
    @Column(name = "coach_application_time")
    private Date coachApplicationTime;
    
    // 教练申请理由
    @Column(name = "coach_application_reason")
    private String coachApplicationReason;
    
    // 用户状态：ACTIVE(活跃), INACTIVE(不活跃), SUSPENDED(已封禁), DELETED(已删除)
    @Column(name = "status")
    private String status = "ACTIVE";
    
    // 封禁原因
    @Column(name = "suspension_reason")
    private String suspensionReason;
    
    // 封禁时间
    @Column(name = "suspension_time")
    private Date suspensionTime;
}