package com.xuyiming.study_blog.service;

import com.xuyiming.study_blog.entity.User;

import java.util.List;
import java.util.Map;

public interface UserService {

    // ================= 原有方法 =================

    // 查询所有用户
    List<User> findAll();

    // 根据用户名查询
    User findByUsername(String username);

    // ================= 修改的方法 =================

    // 1. 注册用户
    // 修改点：不再返回 String，而是直接执行。如果失败，在实现类中抛 RuntimeException
    void register(String username, String password);

    // 2. 登录
    // 修改点：不再返回 User 对象，而是返回包含 token 和 userInfo 的 Map
    Map<String, Object> login(String username, String password);

    // ================= 新增的方法 =================

    // 3. 根据 Token 获取用户信息 (用于前端刷新页面恢复登录状态)
    User getUserInfoByToken(String token);

    // 4. 修改个人信息 (昵称、邮箱等)
    void updateProfile(User user);

    // 5. 修改密码
    void changePassword(Long userId, String oldPassword, String newPassword);

    Map<String, Object> getUserStats(Long userId);

    void updateUserRole(Long userId, String role);
    void deleteUser(Long userId);
    User findById(Long id);
    List<User> findByIds(List<Long> ids);
    // UserService.java
    void resetPassword(Long userId, String newPassword);
}