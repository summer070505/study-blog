package com.xuyiming.study_blog.common;

import lombok.Data;

@Data
public class Result<T> {
    private Integer code; // 状态码
    private String msg;   // 消息
    private T data;       // 数据（泛型，可以是User，也可以是String，也可以是List）

    // 成功的方法
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMsg("操作成功");
        result.setData(data);
        return result;
    }

    // 失败的方法
    public static <T> Result<T> error(String msg) {
        Result<T> result = new Result<>();
        result.setCode(500);
        result.setMsg(msg);
        result.setData(null);
        return result;
    }
}