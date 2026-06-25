package com.hxx.gym.user.service;

import com.hxx.gym.user.dto.UserQueryDTO;
import com.hxx.gym.user.dto.UserResponseDTO;
import com.hxx.gym.user.entity.User;

import java.util.List;

/**
 * 管理员服务接口
 */
public interface AdminService {

    // ========== 用户管理 ==========

    /** 分页查询所有用户 */
    List<UserResponseDTO> listUsers(UserQueryDTO query);

    /** 获取用户总数（用于分页） */
    long countUsers(UserQueryDTO query);

    /** 根据ID查询用户 */
    UserResponseDTO getUserById(Long id);

    /** 更新用户角色 */
    void updateUserRole(Long id, String role);

    /** 更新用户状态（激活/禁用/封禁） */
    void updateUserStatus(Long id, String status, String reason);

    /** 封禁用户 */
    void suspendUser(Long id, String reason);

    /** 解封用户 */
    void unsuspendUser(Long id);

    /** 获取所有教练 */
    List<UserResponseDTO> listTrainers();

    // ========== 教练申请管理 ==========

    /** 查询教练申请列表（支持按状态筛选） */
    List<UserResponseDTO> listCoachApplications(String status);

    /** 处理教练申请 */
    UserResponseDTO processCoachApplication(Long userId, String status);
}
