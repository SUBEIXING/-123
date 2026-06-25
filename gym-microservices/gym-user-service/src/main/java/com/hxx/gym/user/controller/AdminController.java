package com.hxx.gym.user.controller;

import com.hxx.gym.common.result.Result;
import com.hxx.gym.user.dto.*;
import com.hxx.gym.user.service.AdminService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 管理员接口 —— 用户管理 / 教练管理 / 教练申请审批
 *
 * <p>路径规范: /admin/资源[/{id}][/动作]</p>
 * <p>鉴权:    Gateway 转发时携带 JWT，AdminAuthInterceptor 校验 ADMIN 角色</p>
 */
@Slf4j
@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    // ==================== 用户管理 ====================

    /**
     * GET /admin/users — 分页查询用户列表
     */
    @GetMapping("/users")
    public Result<Result.PageResult<List<UserResponseDTO>>> listUsers(@Valid UserQueryDTO query) {
        List<UserResponseDTO> users = adminService.listUsers(query);
        long total = adminService.countUsers(query);
        return Result.success(Result.PageResult.of(total, query.getPage(), query.getSize(), users));
    }

    /**
     * GET /admin/users/{id} — 查询单个用户
     */
    @GetMapping("/users/{id}")
    
    public Result<UserResponseDTO> getUser(@PathVariable Long id) {
        return Result.success(adminService.getUserById(id));
    }

    /**
     * PUT /admin/users/{id}/role — 修改用户角色
     */
    @PutMapping("/users/{id}/role")
    public Result<String> updateUserRole(@PathVariable Long id, @Valid @RequestBody UserRoleUpdateDTO dto) {
        adminService.updateUserRole(id, dto.getRole());
        return Result.success("角色更新成功");
    }

    /**
     * PUT /admin/users/{id}/status — 修改用户状态
     */
    @PutMapping("/users/{id}/status")
    public Result<String> updateUserStatus(@PathVariable Long id, @Valid @RequestBody UserStatusUpdateDTO dto) {
        adminService.updateUserStatus(id, dto.getStatus(), dto.getReason());
        return Result.success("状态更新成功");
    }

    /**
     * POST /admin/users/{id}/suspend — 封禁用户
     */
    @PostMapping("/users/{id}/suspend")
    public Result<String> suspendUser(@PathVariable Long id, @RequestBody(required = false) UserStatusUpdateDTO dto) {
        String reason = dto != null ? dto.getReason() : "管理员封禁";
        adminService.suspendUser(id, reason);
        return Result.success("封禁成功");
    }

    /**
     * POST /admin/users/{id}/unsuspend — 解封用户
     */
    @PostMapping("/users/{id}/unsuspend")
    public Result<String> unsuspendUser(@PathVariable Long id) {
        adminService.unsuspendUser(id);
        return Result.success("解封成功");
    }

    // ==================== 教练管理 ====================

    /**
     * GET /admin/trainers — 获取所有教练
     */
    @GetMapping("/trainers")
    public Result<List<UserResponseDTO>> listTrainers() {
        return Result.success(adminService.listTrainers());
    }

    // ==================== 教练申请管理 ====================

    /**
     * GET /admin/coach-applications — 查询教练申请列表
     */
    @GetMapping("/coach-applications")
    public Result<List<UserResponseDTO>> listCoachApplications(@RequestParam(required = false) String status) {
        return Result.success(adminService.listCoachApplications(status));
    }

    /**
     * PUT /admin/coach-applications/{id} — 处理教练申请
     */
    @PutMapping("/coach-applications/{id}")
    public Result<UserResponseDTO> processCoachApplication(@PathVariable Long id, @Valid @RequestBody CoachApplicationDTO dto) {
        return Result.success(adminService.processCoachApplication(id, dto.getStatus()));
    }
}
