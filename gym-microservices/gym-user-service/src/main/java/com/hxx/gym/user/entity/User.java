package com.hxx.gym.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("user")
public class User {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String username;
    private String password;
    private String email;
    private String phone;
    private String role;
    private String realName;
    private Integer age;
    private String gender;
    private String avatar;
    private Long trainerId;
    private String coachApplicationStatus;
    private Date coachApplicationTime;
    private String coachApplicationReason;
    private String roleApplicationStatus;
    private String requestedRole;
    private String roleApplicationReason;
    private Date roleApplicationTime;
    private Date createTime;
    private Date updateTime;
}
