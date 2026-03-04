package com.lunara.core.base;


import com.lunara.core.message.MessageAccessor;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;

/**
 * 封装返回结果
 *
 * @author bojiangzhou 2019/05/13
 */
@Getter
@Setter
public class Result<T> implements Serializable {
    @Serial
    private static final long serialVersionUID = 812868134008268146L;

    private boolean success;
    private String code;
    private String message;
    private T data;

    public Result() {
    }

    public Result(boolean success, String code) {
        this.success = success;
        this.code = code;
        this.message = MessageAccessor.getMessage(code).desc();
    }

    public Result(boolean success, T data) {
        this.success = success;
        this.code = "success";
        this.data = data;
    }

    public Result(boolean success, String code, T data) {
        this.success = success;
        this.code = code;
        this.message = MessageAccessor.getMessage(code).desc();
        this.data = data;
    }
}
