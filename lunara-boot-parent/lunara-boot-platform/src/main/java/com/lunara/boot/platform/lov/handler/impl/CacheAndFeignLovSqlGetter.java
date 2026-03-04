package com.lunara.boot.platform.lov.handler.impl;

import org.apache.commons.lang3.StringUtils;
import com.lunara.boot.platform.lov.constant.LovConstants;
import com.lunara.boot.platform.lov.feign.LovFeignClient;
import com.lunara.boot.platform.lov.handler.LovSqlGetter;
import com.lunara.common.HZeroCacheKey;
import com.lunara.common.HZeroService;
import com.lunara.core.base.BaseConstants;
import com.lunara.redis.RedisHelper;
import org.springframework.util.Assert;

/**
 * 基于缓存和Feign的SQL语句获取器
 *
 * @author gaokuo.dai@hand-china.com 2018年6月28日上午9:53:26
 */
public class CacheAndFeignLovSqlGetter implements LovSqlGetter {

    private final RedisHelper redisHelper;
    private final LovFeignClient lovFeignClient;

    public CacheAndFeignLovSqlGetter(RedisHelper redisHelper, LovFeignClient lovFeignClient) {
        this.redisHelper = redisHelper;
        this.lovFeignClient = lovFeignClient;
    }

    @Override
    public String getCustomSql(String lovCode, Long tenantId, String lang, Boolean publicQuery) {
        Assert.notNull(lovCode, String.format(LovConstants.ErrorMessage.ERROR_NULL, "lov code"));
        if (tenantId == null) {
            tenantId = BaseConstants.DEFAULT_TENANT_ID;
        }
        String customSql;
        this.redisHelper.setCurrentDatabase(HZeroService.Platform.REDIS_DB);
        customSql = this.redisHelper.hshGet(HZeroCacheKey.Lov.SQL_KEY_PREFIX + lovCode, String.valueOf(tenantId));
        this.redisHelper.clearCurrentDatabase();
        if (StringUtils.isEmpty(customSql)) {
            if (!publicQuery) {
                customSql = this.lovFeignClient.queryLovSql(lovCode, tenantId);
            } else {
                customSql = this.lovFeignClient.queryLovSql(lovCode, tenantId, lang);
            }
        }
        return customSql;
    }

    @Override
    public String getTranslationSql(String lovCode, Long tenantId, String lang, Boolean publicQuery) {
        Assert.notNull(lovCode, String.format(LovConstants.ErrorMessage.ERROR_NULL, "lov code"));
        if (tenantId == null) {
            tenantId = BaseConstants.DEFAULT_TENANT_ID;
        }
        String translationSql;
        this.redisHelper.setCurrentDatabase(HZeroService.Platform.REDIS_DB);
        translationSql = this.redisHelper.hshGet(HZeroCacheKey.Lov.TRANSLATION_SQL_KEY_PREFIX + lovCode, String.valueOf(tenantId));
        this.redisHelper.clearCurrentDatabase();
        if (StringUtils.isEmpty(translationSql)) {
            if (!publicQuery) {
                translationSql = this.lovFeignClient.queryTranslationSql(lovCode, tenantId);
            } else {
                translationSql = this.lovFeignClient.queryTranslationSql(lovCode, tenantId, lang);
            }
        }
        return translationSql;
    }
}
