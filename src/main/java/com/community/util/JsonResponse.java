package com.community.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

/**
 * JSON响应工具类
 */
public class JsonResponse {
    private static final Gson gson = new GsonBuilder().setDateFormat("yyyy-MM-dd").create();
    
    private int code;
    private String message;
    private Object data;

    public JsonResponse(int code, String message, Object data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public static JsonResponse success() {
        return new JsonResponse(200, "操作成功", null);
    }

    public static JsonResponse success(Object data) {
        return new JsonResponse(200, "操作成功", data);
    }

    public static JsonResponse success(String message, Object data) {
        return new JsonResponse(200, message, data);
    }

    public static JsonResponse error(String message) {
        return new JsonResponse(500, message, null);
    }

    public static JsonResponse error(int code, String message) {
        return new JsonResponse(code, message, null);
    }

    public String toJson() {
        return gson.toJson(this);
    }

    // Getters and Setters
    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }
}
