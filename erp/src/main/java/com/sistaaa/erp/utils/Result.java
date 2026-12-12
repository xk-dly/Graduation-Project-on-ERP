package com.sistaaa.erp.utils;

import lombok.Data;

@Data
public class Result<T> {
    private Integer code;
    private String msg;
    private T data;

    private Result() {}

    public static <T>  Result<T> success() {
        Result<T> result = new Result<T>();
        result.setCode(200);
        result.setMsg("成功");
        return result;
    }

    public static <T>  Result<T> success(T data) {
        Result<T> result = new Result<T>();
        result.setCode(200);
        result.setMsg("成功");
        result.setData(data);
        return result;
    }

    public static <T>  Result<T> fail(String msg) {
        Result<T> result = new Result<T>();
        result.setCode(500);
        result.setMsg(msg);
        return result;
    }

    public static <T>  Result<T> fail(Integer code, String msg) {
        Result<T> result = new Result<T>();
        result.setCode(code);
        result.setMsg(msg);
        return result;
    }

}
