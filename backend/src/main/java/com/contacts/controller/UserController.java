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
}
