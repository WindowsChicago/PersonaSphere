package com.contacts.model;

/**
 * 用户信息表实体类
 * 对应数据库表 user_info
 */
public class User {
    /** 用户ID号码（主键） */
    private String userId;
    /** 用户登录密码 */
    private String userPassword;

    public User() {}

    public User(String userId, String userPassword) {
        this.userId = userId;
        this.userPassword = userPassword;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserPassword() {
        return userPassword;
    }

    public void setUserPassword(String userPassword) {
        this.userPassword = userPassword;
    }
}
