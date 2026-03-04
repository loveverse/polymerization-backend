package com.lunara.boot.platform.entity.feign.fallback;

import com.lunara.boot.platform.entity.feign.EntityRegistFeignClient;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * Lov服务Feign客户端fall back工厂类
 *
 * @author xingxing.wu@hand-china.com 2019/07/08 16:15
 */
@Component
public class EntityRegistFeignClientFallbackFactory implements FallbackFactory<EntityRegistFeignClient> {

    private Logger logger = LoggerFactory.getLogger(EntityRegistFeignClientFallbackFactory.class);
    @Resource
    private EntityRegistFeignClient entiryRegistFeignClient;

    @Override
    public EntityRegistFeignClient create(Throwable throwable) {
        logger.error(throwable.getMessage(), throwable);
        return entiryRegistFeignClient;
    }
}
