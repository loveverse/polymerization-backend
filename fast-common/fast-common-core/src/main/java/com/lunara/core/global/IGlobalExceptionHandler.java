package com.lunara.core.global;

import com.lunara.core.http.ResponseData;
import jakarta.servlet.http.HttpServletRequest;

/**
 * @author love
 * @since 2025/4/9
 */
@FunctionalInterface
public interface IGlobalExceptionHandler<T extends Throwable> {
    ResponseData<Void> handle(HttpServletRequest req, T ex);
}
