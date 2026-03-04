package com.lunara.core.async;

import lombok.Getter;

/**
 * 异步任务状态
 * @author XCXCXCXCX
 * @date 2019/8/7
 */
@Getter
public enum AsyncTaskState {

    /**
     * 正在进行
     */
    DOING("doing"),
    /**
     * 已结束
     */
    DONE("done"),
    /**
     * 已取消
     */
    CANCELLED("cancelled");

    private String code;

    AsyncTaskState(String code) {
        this.code = code;
    }

    @Override
    public String toString() {
        return code;
    }
}
