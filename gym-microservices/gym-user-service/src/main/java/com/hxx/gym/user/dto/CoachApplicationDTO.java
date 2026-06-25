package com.hxx.gym.user.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

/**
 * 教练申请处理请求
 */
@Data
public class CoachApplicationDTO {
    @NotBlank(message = "处理状态不能为空")
    private String status;          // APPROVED / REJECTED
}
