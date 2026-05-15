package com.hxx.gym.user.service;

import com.hxx.gym.user.entity.User;
import java.util.List;

public interface UserService {
    User login(String username, String password);
    void register(User user);
    User getUserByUsername(String username);
    User getUserById(Long id);
    void updateUser(User user);
    void deleteUser(Long id);
    List<User> getTrainers();
    User submitCoachApplication(Long userId, String reason);
    User processCoachApplication(Long userId, String status);
    List<User> getCoachApplications(String status);
    List<User> getAllCoachApplications();
    User submitRoleApplication(Long userId, String requestedRole, String reason);
    User processRoleApplication(Long userId, String status);
    List<User> getRoleApplications(String status);
    List<User> getAllRoleApplications();
    void updateTrainer(Long userId, Long trainerId);
    List<User> getStudentsByTrainerId(Long trainerId, String username, String phone);
}
