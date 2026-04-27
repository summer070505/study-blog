package com.xuyiming.study_blog.controller;

import com.xuyiming.study_blog.common.JwtUtil;
import com.xuyiming.study_blog.service.RedisService;
import com.xuyiming.study_blog.util.MinioFileUploadUtil;
import com.xuyiming.study_blog.common.Result;
import com.xuyiming.study_blog.entity.User;
import com.xuyiming.study_blog.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.HashMap;
import java.util.List;
import java.util.Map; // 【新增】需要导入 Map

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private MinioFileUploadUtil fileUploadUtil;

    @Autowired
    private RedisService redisService;

    // 1. 查询所有
    @GetMapping("/list")
    public Result<List<User>> getAllUsers() {
        return Result.success(userService.findAll());
    }

    // 2. 根据用户名查询
    @GetMapping("/find")
    public Result<User> getUserByUsername(@RequestParam String username) {
        User user = userService.findByUsername(username);
        if (user != null) {
            return Result.success(user);
        } else {
            return Result.error("用户不存在");
        }
    }

    // 3. 添加用户（注册）
    @PostMapping("/register") // 建议改为 PostMapping
    public Result<String> register(@RequestParam String username, @RequestParam String password) {
        try {
            // 调用 Service，如果成功则无异常，如果失败会抛出 RuntimeException
            userService.register(username, password);
            return Result.success("注册成功");
        } catch (RuntimeException e) {
            // 捕获 Service 层抛出的异常（如"用户名已存在"）
            return Result.error(e.getMessage());
        }
    }

    // 4. 登录接口
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody User user) {
        try {
            // 调用 Service，返回包含 Token 的 Map
            Map<String, Object> loginResult = userService.login(user.getUsername(), user.getPassword());
            return Result.success(loginResult);
        } catch (RuntimeException e) { // 捕获 Service 层抛出的异常（如"密码错误"）
            return Result.error(e.getMessage());
        }
    }

    // 5. 获取当前用户信息接口
    @GetMapping("/info")
    public Result<User> getCurrentUserInfo(@RequestHeader("Authorization") String token) {
        try {
            // 移除 "Bearer " 前缀
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            User user = userService.getUserInfoByToken(token);
            if (user != null) {
                // 不返回密码
                user.setPassword(null);
                return Result.success(user);
            } else {
                return Result.error("用户信息获取失败");
            }
        } catch (Exception e) {
            return Result.error("获取用户信息时发生错误");
        }
    }

    // 6. 更新用户信息接口
    @PutMapping("/profile")
    public Result<String> updateProfile(@RequestHeader("Authorization") String token, @RequestBody User user) {
        try {
            // 移除 "Bearer " 前缀
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            User currentUser = userService.getUserInfoByToken(token);
            if (currentUser != null) {
                // 设置ID以确保更新的是当前用户
                user.setId(currentUser.getId());
                userService.updateProfile(user);
                return Result.success("用户信息更新成功");
            } else {
                return Result.error("用户未登录或信息无效");
            }
        } catch (Exception e) {
            return Result.error("更新用户信息时发生错误");
        }
    }

    // 7. 修改密码接口
    @PutMapping("/password")
    public Result<String> changePassword(
            @RequestHeader("Authorization") String token,
            @RequestParam Long userId,
            @RequestParam String oldPassword,
            @RequestParam String newPassword) {
        try {
            // 移除 "Bearer " 前缀
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            userService.changePassword(userId, oldPassword, newPassword);
            return Result.success("密码修改成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    // 8. 上传头像接口
    @PostMapping(value = "/avatar", consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<Map<String, Object>> uploadAvatar(
            @RequestParam("file") MultipartFile file,
            @RequestHeader("Authorization") String token) {
        try {
            // 移除 "Bearer " 前缀
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            
            User currentUser = userService.getUserInfoByToken(token);
            if (currentUser == null) {
                return Result.error("用户未登录");
            }
            
            // 验证文件类型
            String contentType = file.getContentType();
            if (contentType == null || (!contentType.equals("image/jpeg") && !contentType.equals("image/png"))) {
                return Result.error("只支持JPG和PNG格式的图片");
            }
            
            // 验证文件大小 (最大2MB)
            if (file.getSize() > 2 * 1024 * 1024) {
                return Result.error("文件大小不能超过2MB");
            }
            
            // 使用现有的文件上传工具
            String filePath = fileUploadUtil.uploadFile(file);
            
            // 构建返回数据
            Map<String, Object> result = new HashMap<>();
            result.put("url", filePath);
            result.put("filename", file.getOriginalFilename());
            
            return Result.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("上传失败: " + e.getMessage());
        }
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> getUserStats(@RequestHeader("Authorization") String token) {
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        Long userId = JwtUtil.getUserIdFromToken(token);
        if (userId == null) {
            return Result.error("用户未登录");
        }
        Map<String, Object> stats = userService.getUserStats(userId);
        return Result.success(stats);
    }

    @GetMapping("/{id}")
    public Result<User> getUserById(@PathVariable Long id) {
        User user = userService.findById(id);
        if (user != null) {
            user.setPassword(null);
            return Result.success(user);
        }
        return Result.error("用户不存在");
    }
    @PostMapping("/upload/image")
    public Result<Map<String, String>> uploadImage(@RequestParam("file") MultipartFile file,
                                                   @RequestHeader("Authorization") String token) throws Exception {
        // 可选：验证登录
        if (token != null && token.startsWith("Bearer ")) token = token.substring(7);
        Long userId = JwtUtil.getUserIdFromToken(token);
        if (userId == null) return Result.error("请先登录");

        String url = fileUploadUtil.uploadFile(file);
        Map<String, String> result = new HashMap<>();
        result.put("url", url);
        return Result.success(result);
    }

    @PostMapping("/logout")
    public Result<String> logout(@RequestHeader("Authorization") String token) {
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        long expiration = JwtUtil.getExpirationTime(token);
        System.out.println("logout token: " + token + ", expiration: " + expiration);
        if (expiration > 0) {
            redisService.set("blacklist:" + token, "logout", expiration / 1000);
            System.out.println("blacklist key added");
        }
        return Result.success("退出成功");
    }
}