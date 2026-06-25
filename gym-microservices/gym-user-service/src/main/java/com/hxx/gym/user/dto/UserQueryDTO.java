package com.hxx.gym.user.dto;

import lombok.Data;

/**
 * 用户查询条件
 */
@Data
public class UserQueryDTO {
    private String username;
    private String phone;
    private String email;
    private String role;            // USER / TRAINER / ADMIN
    private String status;          // ACTIVE / INACTIVE / SUSPENDED
    private Integer page = 1;
    private Integer size = 10;
}
