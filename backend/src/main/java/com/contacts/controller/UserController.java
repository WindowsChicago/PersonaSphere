package com.contacts.controller;

import com.contacts.util.DBUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 用户控制器
 * 处理用户登录相关请求
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private DBUtil dbUtil;

    /**
     * 用户登录验证
     * 接收用户输入的账号密码，验证并返回结果
     */
    @PostMapping("/login")
    public ApiResponse login(@RequestBody Map<String, String> loginData) {
        String userId = loginData.get("userId");
        String password = loginData.get("password");

        // 参数校验
        if (userId == null || userId.trim().isEmpty()) {
            return ApiResponse.error("用户ID不能为空");
        }
        if (password == null || password.trim().isEmpty()) {
            return ApiResponse.error("密码不能为空");
        }

        LOGGER.info("用户登录请求, userId: {}", userId);
        String storedPassword = dbUtil.getUser(userId.trim());
        if (storedPassword == null) {
            return ApiResponse.error("用户不存在");
        }
        if (!storedPassword.equals(password.trim())) {
            return ApiResponse.error("密码错误");
        }

        // 获取用户头像
        String userPic = dbUtil.getUserPic(userId.trim());
        Map<String, String> result = new java.util.HashMap<>();
        result.put("userId", userId.trim());
        result.put("userPic", userPic != null ? userPic : "default.png");

        LOGGER.info("用户登录成功, userId: {}", userId);
        return ApiResponse.success("登录成功", result);
    }

    /** 获取用户信息 */
    @GetMapping("/info")
    public ApiResponse getInfo(@RequestParam String userId) {
        if (userId == null || userId.trim().isEmpty()) return ApiResponse.error("用户ID不能为空");
        if (dbUtil.getUser(userId.trim()) == null) return ApiResponse.error("用户不存在");
        String pic = dbUtil.getUserPic(userId.trim());
        Map<String, String> result = new java.util.HashMap<>();
        result.put("userId", userId.trim());
        result.put("userPic", pic != null ? pic : "");
        return ApiResponse.success(result);
    }

    /** 修改密码 */
    @PutMapping("/password")
    public ApiResponse changePassword(@RequestBody Map<String, String> data) {
        String userId = data.get("userId");
        String oldPwd = data.get("oldPassword");
        String newPwd = data.get("newPassword");
        if (userId == null || userId.trim().isEmpty()) return ApiResponse.error("用户ID不能为空");
        if (oldPwd == null || oldPwd.trim().isEmpty()) return ApiResponse.error("旧密码不能为空");
        if (newPwd == null || newPwd.trim().isEmpty()) return ApiResponse.error("新密码不能为空");
        if (newPwd.trim().length() > 20) return ApiResponse.error("密码不能超过20位");
        String stored = dbUtil.getUser(userId.trim());
        if (stored == null) return ApiResponse.error("用户不存在");
        if (!stored.equals(oldPwd.trim())) return ApiResponse.error("旧密码错误");
        if (dbUtil.updatePassword(userId.trim(), newPwd.trim())) {
            return ApiResponse.success("密码修改成功", null);
        }
        return ApiResponse.error("修改失败");
    }

    /** 重置用户头像 */
    @DeleteMapping("/avatar")
    public ApiResponse resetAvatar(@RequestParam String userId) {
        if (userId == null || userId.trim().isEmpty()) return ApiResponse.error("用户ID不能为空");
        dbUtil.resetUserPic(userId.trim());
        return ApiResponse.success("头像已重置", null);
    }

    /** 注销账户 */
    @DeleteMapping("/account")
    public ApiResponse deleteAccount(@RequestParam String userId, @RequestParam String password) {
        if (userId == null || userId.trim().isEmpty()) return ApiResponse.error("用户ID不能为空");
        String stored = dbUtil.getUser(userId.trim());
        if (stored == null) return ApiResponse.error("用户不存在");
        if (!stored.equals(password)) return ApiResponse.error("密码错误");
        return dbUtil.deleteUser(userId.trim()) ? ApiResponse.success("账户已注销", null) : ApiResponse.error("注销失败");
    }

    /** 注册新用户 */
    @PostMapping("/register")
    public ApiResponse register(@RequestBody Map<String, String> data) {
        String userId = data.get("userId");
        String password = data.get("password");

        if (userId == null || userId.trim().isEmpty()) {
            return ApiResponse.error("用户ID不能为空");
        }
        if (userId.trim().length() > 10) {
            return ApiResponse.error("用户ID不能超过10位");
        }
        if (password == null || password.trim().isEmpty()) {
            return ApiResponse.error("密码不能为空");
        }
        if (password.trim().length() > 20) {
            return ApiResponse.error("密码不能超过20位");
        }
        // 检查是否已存在
        if (dbUtil.getUser(userId.trim()) != null) {
            return ApiResponse.error("该用户ID已被注册");
        }
        boolean success = dbUtil.addUser(userId.trim(), password.trim());
        if (success) {
            LOGGER.info("用户注册成功, userId: {}", userId);
            return ApiResponse.success("注册成功", null);
        }
        return ApiResponse.error("注册失败，请重试");
    }

    /** 获取用户个性化设置 */
    @GetMapping("/settings")
    public ApiResponse getSettings(@RequestParam String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            return ApiResponse.error("用户ID不能为空");
        }
        if (dbUtil.getUser(userId.trim()) == null) {
            return ApiResponse.error("用户不存在");
        }
        String json = dbUtil.getUserSettings(userId.trim());
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("userId", userId.trim());
        result.put("settings", json != null ? json : "{}");
        return ApiResponse.success(result);
    }

    /** 保存用户个性化设置 */
    @PutMapping("/settings")
    public ApiResponse saveSettings(@RequestBody Map<String, String> data) {
        String userId = data.get("userId");
        String settings = data.get("settings");
        if (userId == null || userId.trim().isEmpty()) {
            return ApiResponse.error("用户ID不能为空");
        }
        if (dbUtil.getUser(userId.trim()) == null) {
            return ApiResponse.error("用户不存在");
        }
        boolean success = dbUtil.saveUserSettings(userId.trim(), settings);
        if (success) {
            return ApiResponse.success("设置已保存", null);
        }
        return ApiResponse.error("保存失败");
    }
}
