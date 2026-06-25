package com.hxx.gym.user.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

/**
 * 用户状态更新请求
 */
@Data
public class UserStatusUpdateDTO {
    @NotBlank(message = "状态不能为空")
    private String status;          // ACTIVE / INACTIVE / SUSPENDED
    private String reason;          // 封禁原因（SUSPENDED时必填）
}
