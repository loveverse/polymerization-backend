package com.lunara.boot.oauth.domain.service.impl;

import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import com.lunara.boot.oauth.domain.service.PasswordErrorTimesService;
import com.lunara.common.HZeroService;
import com.lunara.redis.RedisHelper;
import com.lunara.redis.safe.SafeRedisHelper;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.concurrent.TimeUnit;

/**
 *
 * @author bojiangzhou 2019/08/06
 */
public class PasswordErrorTimesServiceImpl implements PasswordErrorTimesService {

    private static final String LOGIN_ERROR_TIMES_KEY = HZeroService.Oauth.CODE + ":login_error_times:";

    @Resource
    private RedisHelper redisHelper;

    @Override
    public long increaseErrorTimes(Long userId) {
        return SafeRedisHelper.execute(HZeroService.Oauth.REDIS_DB, () -> {
            long times = redisHelper.strIncrement(LOGIN_ERROR_TIMES_KEY + userId, 1L);
            redisHelper.setExpire(LOGIN_ERROR_TIMES_KEY + userId, 24, TimeUnit.HOURS);
            return times;
        });
    }

    @Override
    public void clearErrorTimes(Long userId) {
        SafeRedisHelper.execute(HZeroService.Oauth.REDIS_DB, () -> {
            redisHelper.delKey(LOGIN_ERROR_TIMES_KEY + userId);
        });
    }

    @Override
    public long getErrorTimes(Long userId) {
        return SafeRedisHelper.execute(HZeroService.Oauth.REDIS_DB, () -> {
            String str = redisHelper.strGet(LOGIN_ERROR_TIMES_KEY + userId);
            return StringUtils.isNotBlank(str) ? Long.parseLong(str) : 0L;
        });
    }
}
