package com.hxx.gym.user.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

/**
 * 用户角色更新请求
 */
@Data
public class UserRoleUpdateDTO {
    @NotBlank(message = "角色不能为空")
    private String role;            // USER / TRAINER / ADMIN
}
