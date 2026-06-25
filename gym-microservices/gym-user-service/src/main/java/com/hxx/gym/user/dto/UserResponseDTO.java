package com.hxx.gym.user.dto;

import lombok.Builder;
import lombok.Data;

/**
 * 用户响应（脱敏，不含密码）
 */
@Data
@Builder
public class UserResponseDTO {
    private Long id;
    private String username;
    private String email;
    private String phone;
    private String role;
    private String realName;
    private Integer age;
    private String gender;
    private String avatar;
    private String status;
    private String coachApplicationStatus;
    private String coachApplicationReason;
    private String coachApplicationTime;
    private Long trainerId;
    private String createTime;
    private String updateTime;
}
