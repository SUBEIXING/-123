package com.hxx.gym.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hxx.gym.user.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserMapper extends BaseMapper<User> {
    User findByUsername(@Param("username") String username);
    List<User> findByRole(@Param("role") String role);
    List<User> findByCoachApplicationStatus(@Param("status") String status);
    List<User> findByRoleApplicationStatus(@Param("status") String status);
    List<User> findByTrainerId(@Param("trainerId") Long trainerId);
    List<User> findByTrainerIdAndUsernameContaining(@Param("trainerId") Long trainerId, @Param("username") String username);
    List<User> findByTrainerIdAndPhoneContaining(@Param("trainerId") Long trainerId, @Param("phone") String phone);
}
