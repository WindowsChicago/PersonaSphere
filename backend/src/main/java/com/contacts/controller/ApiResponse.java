package com.contacts.controller;

import java.util.HashMap;
import java.util.Map;

/**
 * 统一API响应结果封装
 */
public class ApiResponse {
    private int code;
    private String message;
    private Object data;

    public static ApiResponse success(String message, Object data) {
        ApiResponse response = new ApiResponse();
        response.code = 200;
        response.message = message;
        response.data = data;
        return response;
    }

    public static ApiResponse success(Object data) {
        return success("操作成功", data);
    }

    public static ApiResponse error(String message) {
        ApiResponse response = new ApiResponse();
        response.code = 500;
        response.message = message;
        response.data = null;
        return response;
    }

    public static ApiResponse error(int code, String message) {
        ApiResponse response = new ApiResponse();
        response.code = code;
        response.message = message;
        response.data = null;
        return response;
    }

    public int getCode() { return code; }
    public void setCode(int code) { this.code = code; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public Object getData() { return data; }
    public void setData(Object data) { this.data = data; }
}
