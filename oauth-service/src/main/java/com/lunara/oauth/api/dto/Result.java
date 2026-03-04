package com.lunara.oauth.api.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 返回结果
 *
 * @author bojiangzhou 2019/03/05
 */
@Setter
@Getter
@NoArgsConstructor
public class Result {

    private boolean success;
    private String code;
    private String message;
    private Object data;

    public Result(boolean success) {
        this.success = success;
    }

    public Result(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    public Result(boolean success, String code, String message) {
        this.success = success;
        this.code = code;
        this.message = message;
    }

}
