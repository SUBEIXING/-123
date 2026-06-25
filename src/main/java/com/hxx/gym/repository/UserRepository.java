package com.hxx.gym.repository;

import com.hxx.gym.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    User findByUsername(String username);
    User findByEmail(String email);
    // 根据教练ID查询学员
    List<User> findByTrainerId(Long trainerId);
    // 根据教练ID和用户名查询学员
    List<User> findByTrainerIdAndUsernameContaining(Long trainerId, String username);
    // 根据教练ID和手机号查询学员
    List<User> findByTrainerIdAndPhoneContaining(Long trainerId, String phone);
    // 查询所有教练
    List<User> findByRole(String role);
    // 根据教练申请状态查询用户
    List<User> findByCoachApplicationStatus(String coachApplicationStatus);
    // 根据用户状态查询
    List<User> findByStatus(String status);
}