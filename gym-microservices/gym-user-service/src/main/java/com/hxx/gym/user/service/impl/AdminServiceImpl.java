package com.hxx.gym.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hxx.gym.common.exception.BusinessException;
import com.hxx.gym.user.dto.UserQueryDTO;
import com.hxx.gym.user.dto.UserResponseDTO;
import com.hxx.gym.user.entity.User;
import com.hxx.gym.user.mapper.UserMapper;
import com.hxx.gym.user.service.AdminService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 管理员服务实现
 */
@Slf4j
@Service
public class AdminServiceImpl implements AdminService {

    private static final List<String> VALID_ROLES = Arrays.asList("USER", "TRAINER", "ADMIN");
    private static final List<String> VALID_STATUSES = Arrays.asList("ACTIVE", "INACTIVE", "SUSPENDED", "DELETED");

    @Autowired
    private UserMapper userMapper;

    // ==================== 工具方法 ====================

    private UserResponseDTO toDTO(User u) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return UserResponseDTO.builder()
                .id(u.getId())
                .username(u.getUsername())
                .email(u.getEmail())
                .phone(u.getPhone())
                .role(u.getRole())
                .realName(u.getRealName())
                .age(u.getAge())
                .gender(u.getGender())
                .avatar(u.getAvatar())
                .status(u.getCoachApplicationStatus() != null ? u.getCoachApplicationStatus() : "ACTIVE")
                .coachApplicationStatus(u.getCoachApplicationStatus())
                .coachApplicationReason(u.getCoachApplicationReason())
                .coachApplicationTime(u.getCoachApplicationTime() != null ? sdf.format(u.getCoachApplicationTime()) : null)
                .trainerId(u.getTrainerId())
                .createTime(u.getCreateTime() != null ? sdf.format(u.getCreateTime()) : null)
                .updateTime(u.getUpdateTime() != null ? sdf.format(u.getUpdateTime()) : null)
                .build();
    }

    private LambdaQueryWrapper<User> buildQueryWrapper(UserQueryDTO query) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (query.getUsername() != null && !query.getUsername().isEmpty()) {
            wrapper.like(User::getUsername, query.getUsername());
        }
        if (query.getPhone() != null && !query.getPhone().isEmpty()) {
            wrapper.like(User::getPhone, query.getPhone());
        }
        if (query.getEmail() != null && !query.getEmail().isEmpty()) {
            wrapper.like(User::getEmail, query.getEmail());
        }
        if (query.getRole() != null && !query.getRole().isEmpty()) {
            wrapper.eq(User::getRole, query.getRole());
        }
        wrapper.orderByDesc(User::getCreateTime);
        return wrapper;
    }

    // ==================== 用户管理 ====================

    @Override
    public List<UserResponseDTO> listUsers(UserQueryDTO query) {
        LambdaQueryWrapper<User> wrapper = buildQueryWrapper(query);
        Page<User> page = new Page<>(query.getPage(), query.getSize());
        Page<User> result = userMapper.selectPage(page, wrapper);
        return result.getRecords().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    public long countUsers(UserQueryDTO query) {
        LambdaQueryWrapper<User> wrapper = buildQueryWrapper(query);
        return userMapper.selectCount(wrapper);
    }

    @Override
    public UserResponseDTO getUserById(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw BusinessException.notFound("用户不存在: id=" + id);
        }
        return toDTO(user);
    }

    @Override
    @Transactional
    public void updateUserRole(Long id, String role) {
        if (!VALID_ROLES.contains(role)) {
            throw BusinessException.badRequest("无效的角色: " + role);
        }
        User user = userMapper.selectById(id);
        if (user == null) {
            throw BusinessException.notFound("用户不存在: id=" + id);
        }
        user.setRole(role);
        user.setUpdateTime(new Date());
        userMapper.updateById(user);
        log.info("管理员更新用户角色: userId={}, role={}", id, role);
    }

    @Override
    @Transactional
    public void updateUserStatus(Long id, String status, String reason) {
        if (!VALID_STATUSES.contains(status)) {
            throw BusinessException.badRequest("无效的状态: " + status);
        }
        User user = userMapper.selectById(id);
        if (user == null) {
            throw BusinessException.notFound("用户不存在: id=" + id);
        }
        if ("SUSPENDED".equals(status)) {
            user.setCoachApplicationStatus(status); // 复用 status 字段
            user.setCoachApplicationReason(reason != null ? reason : "管理员操作");
            user.setCoachApplicationTime(new Date());
        } else if ("ACTIVE".equals(status)) {
            user.setCoachApplicationStatus("ACTIVE");
            user.setCoachApplicationReason(null);
            user.setCoachApplicationTime(null);
        }
        user.setUpdateTime(new Date());
        userMapper.updateById(user);
        log.info("管理员更新用户状态: userId={}, status={}", id, status);
    }

    @Override
    @Transactional
    public void suspendUser(Long id, String reason) {
        updateUserStatus(id, "SUSPENDED", reason);
    }

    @Override
    @Transactional
    public void unsuspendUser(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw BusinessException.notFound("用户不存在: id=" + id);
        }
        user.setCoachApplicationStatus("ACTIVE");
        user.setCoachApplicationReason(null);
        user.setCoachApplicationTime(null);
        user.setUpdateTime(new Date());
        userMapper.updateById(user);
        log.info("管理员解封用户: userId={}", id);
    }

    @Override
    public List<UserResponseDTO> listTrainers() {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getRole, "TRAINER")
               .orderByDesc(User::getCreateTime);
        return userMapper.selectList(wrapper).stream().map(this::toDTO).collect(Collectors.toList());
    }

    // ==================== 教练申请管理 ====================

    @Override
    public List<UserResponseDTO> listCoachApplications(String status) {
        List<User> users;
        if (status != null && !status.isEmpty()) {
            users = userMapper.findByCoachApplicationStatus(status);
        } else {
            LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
            wrapper.isNotNull(User::getCoachApplicationStatus)
                   .ne(User::getCoachApplicationStatus, "")
                   .orderByDesc(User::getCoachApplicationTime);
            users = userMapper.selectList(wrapper);
        }
        return users.stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public UserResponseDTO processCoachApplication(Long userId, String status) {
        if (!"APPROVED".equals(status) && !"REJECTED".equals(status)) {
            throw BusinessException.badRequest("无效的处理状态: " + status);
        }
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw BusinessException.notFound("用户不存在: id=" + userId);
        }
        user.setCoachApplicationStatus(status);
        user.setUpdateTime(new Date());
        if ("APPROVED".equals(status)) {
            user.setRole("TRAINER");
        }
        userMapper.updateById(user);
        log.info("处理教练申请: userId={}, status={}", userId, status);
        return toDTO(user);
    }
}
