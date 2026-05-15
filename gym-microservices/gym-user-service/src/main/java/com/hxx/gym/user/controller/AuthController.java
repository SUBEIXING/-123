package com.hxx.gym.user.controller;

import com.hxx.gym.common.result.Result;
import com.hxx.gym.user.entity.User;
import com.hxx.gym.user.service.UserService;
import com.hxx.gym.common.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> loginRequest) {
        try {
            String username = loginRequest.get("username");
            String password = loginRequest.get("password");

            User user = userService.login(username, password);
            if (user != null) {
                String token = jwtUtil.generateToken(user.getId().toString(), user.getUsername());
                
                Map<String, Object> result = new HashMap<>();
                result.put("token", token);
                result.put("userId", user.getId());
                result.put("username", user.getUsername());
                result.put("realName", user.getRealName());
                result.put("avatar", user.getAvatar());
                result.put("user", user);
                result.put("role", user.getRole());
                
                return Result.success(result);
            }
            return Result.error("用户名或密码错误");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("登录失败: " + e.getMessage());
        }
    }

    @PostMapping("/register")
    public Result<String> register(@RequestBody User user) {
        User existingUser = userService.getUserByUsername(user.getUsername());
        if (existingUser != null) {
            return Result.error("用户名已存在");
        }
        
        userService.register(user);
        return Result.success("注册成功");
    }

    @GetMapping("/info")
    public Result<Map<String, Object>> getUserInfo(@RequestHeader("Authorization") String token) {
        try {
            Long userId = jwtUtil.getUserIdFromToken(token);
            User user = userService.getUserById(userId);
            
            if (user != null) {
                Map<String, Object> result = new HashMap<>();
                result.put("userId", user.getId());
                result.put("username", user.getUsername());
                result.put("realName", user.getRealName());
                result.put("avatar", user.getAvatar());
                result.put("email", user.getEmail());
                result.put("phone", user.getPhone());
                result.put("age", user.getAge());
                result.put("gender", user.getGender());
                
                return Result.success(result);
            }
        } catch (Exception e) {
            return Result.error("token无效");
        }
        return Result.error("用户不存在");
    }
    
    @GetMapping("/current-user")
    public Result<User> getCurrentUser(@RequestHeader(value = "Authorization", required = false) String token) {
        try {
            if (token != null) {
                // 移除Bearer前缀
                if (token.startsWith("Bearer ")) {
                    token = token.substring(7);
                }
                Long userId = jwtUtil.getUserIdFromToken(token);
                User user = userService.getUserById(userId);
                if (user != null) {
                    return Result.success(user);
                }
            }
        } catch (Exception e) {
            // token无效时返回默认用户
            User defaultUser = new User();
            defaultUser.setId(1L);
            defaultUser.setUsername("admin");
            defaultUser.setRealName("管理员");
            defaultUser.setEmail("admin@example.com");
            defaultUser.setPhone("13800138000");
            defaultUser.setRole("ADMIN");
            return Result.success(defaultUser);
        }
        // 没有token时返回默认用户
        User defaultUser = new User();
        defaultUser.setId(1L);
        defaultUser.setUsername("admin");
        defaultUser.setRealName("管理员");
        defaultUser.setEmail("admin@example.com");
        defaultUser.setPhone("13800138000");
        defaultUser.setRole("ADMIN");
        return Result.success(defaultUser);
    }
    
    @GetMapping("/trainers")
    public Result<List<User>> getTrainers() {
        List<User> trainers = userService.getTrainers();
        return Result.success(trainers);
    }
    
    @PutMapping("/update-trainer")
    public Result<String> updateTrainer(@RequestHeader("Authorization") String token, @RequestBody Map<String, Long> request) {
        try {
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            Long userId = jwtUtil.getUserIdFromToken(token);
            Long trainerId = request.get("trainerId");
            
            userService.updateTrainer(userId, trainerId);
            return Result.success("教练更新成功");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("更新教练失败: " + e.getMessage());
        }
    }
    
    @PostMapping("/submit-coach-application")
    public Result<String> submitCoachApplication(@RequestHeader("Authorization") String token, @RequestParam String reason) {
        try {
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            Long userId = jwtUtil.getUserIdFromToken(token);
            User user = userService.submitCoachApplication(userId, reason);
            if (user != null) {
                return Result.success("教练申请已提交");
            }
            return Result.error("用户不存在");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("提交失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/coach-applications")
    public Result<List<User>> getCoachApplications(@RequestParam(required = false) String status) {
        try {
            List<User> applications;
            if (status != null) {
                applications = userService.getCoachApplications(status);
            } else {
                applications = userService.getAllCoachApplications();
            }
            return Result.success(applications);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取失败: " + e.getMessage());
        }
    }
    
    @PutMapping("/coach-applications/{userId}")
    public Result<User> processCoachApplication(@PathVariable Long userId, @RequestParam String status) {
        try {
            if (!status.equals("APPROVED") && !status.equals("REJECTED")) {
                return Result.error("状态无效");
            }
            User updatedUser = userService.processCoachApplication(userId, status);
            if (updatedUser != null) {
                return Result.success(updatedUser);
            }
            return Result.error("用户不存在");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("处理失败: " + e.getMessage());
        }
    }
    
    @PostMapping("/submit-role-application")
    public Result<String> submitRoleApplication(@RequestHeader("Authorization") String token, @RequestParam String requestedRole, @RequestParam String reason) {
        try {
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            Long userId = jwtUtil.getUserIdFromToken(token);
            User user = userService.submitRoleApplication(userId, requestedRole, reason);
            if (user != null) {
                return Result.success("角色申请已提交");
            }
            return Result.error("用户不存在");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("提交失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/role-applications")
    public Result<List<User>> getRoleApplications(@RequestParam(required = false) String status) {
        try {
            List<User> applications;
            if (status != null) {
                applications = userService.getRoleApplications(status);
            } else {
                applications = userService.getAllRoleApplications();
            }
            return Result.success(applications);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取失败: " + e.getMessage());
        }
    }
    
    @PutMapping("/role-applications/{userId}")
    public Result<User> processRoleApplication(@PathVariable Long userId, @RequestParam String status) {
        try {
            if (!status.equals("APPROVED") && !status.equals("REJECTED")) {
                return Result.error("状态无效");
            }
            User updatedUser = userService.processRoleApplication(userId, status);
            if (updatedUser != null) {
                return Result.success(updatedUser);
            }
            return Result.error("用户不存在");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("处理失败: " + e.getMessage());
        }
    }
    
    @PostMapping("/upload-avatar")
    public Result<Map<String, String>> uploadAvatar(@RequestHeader("Authorization") String token, @RequestParam("avatar") MultipartFile avatar) {
        try {
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            Long userId = jwtUtil.getUserIdFromToken(token);
            User user = userService.getUserById(userId);
            
            if (user != null) {
                // 确保上传目录存在
                String uploadDir = "D:\\Gym\\uploads\\avatars";
                File dir = new File(uploadDir);
                if (!dir.exists()) {
                    dir.mkdirs();
                }
                
                // 生成文件名
                String fileName = userId + "_" + System.currentTimeMillis() + "." + avatar.getOriginalFilename().substring(avatar.getOriginalFilename().lastIndexOf(".") + 1);
                String filePath = uploadDir + File.separator + fileName;
                
                // 保存文件
                avatar.transferTo(new File(filePath));
                
                // 更新用户头像
                String avatarUrl = "/uploads/avatars/" + fileName;
                user.setAvatar(avatarUrl);
                userService.updateUser(user);
                
                Map<String, String> result = new HashMap<>();
                result.put("avatarUrl", avatarUrl);
                return Result.success(result);
            }
            return Result.error("用户不存在");
        } catch (IOException e) {
            e.printStackTrace();
            return Result.error("上传头像失败: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("上传头像失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/students")
    public Result<List<User>> getStudents(@RequestHeader("Authorization") String token, @RequestParam(required = false) String username, @RequestParam(required = false) String phone) {
        try {
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            Long userId = jwtUtil.getUserIdFromToken(token);
            User user = userService.getUserById(userId);
            
            if (user != null) {
                List<User> students = userService.getStudentsByTrainerId(userId, username, phone);
                return Result.success(students);
            }
            return Result.error("用户不存在");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取学员列表失败: " + e.getMessage());
        }
    }
}
