package com.lunara.core.exception;


import com.lunara.core.base.BaseConstants;

import java.io.Serial;

/**
 * 乐观锁更新异常
 *
 * @author bojiangzhou 2018/07/01
 */
public class OptimisticLockException extends RuntimeException {
    @Serial
    private static final long serialVersionUID = -4289111887481382553L;

    public OptimisticLockException() {
        super(BaseConstants.ErrorCode.OPTIMISTIC_LOCK);
    }

}
