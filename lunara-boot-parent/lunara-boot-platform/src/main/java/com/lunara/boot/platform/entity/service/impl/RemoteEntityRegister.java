package com.lunara.boot.platform.entity.service.impl;

import com.lunara.boot.platform.entity.dto.RegistParam;
import com.lunara.boot.platform.entity.dto.SupportTypeEnum;
import com.lunara.boot.platform.entity.feign.EntityRegistFeignClient;
import com.lunara.boot.platform.entity.service.EntityRegisterExecutor;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 远程注册实现类
 *
 * @author xingxing.wu@hand-china.com 2019/07/17 21:55
 */
@Service
public class RemoteEntityRegister implements EntityRegisterExecutor {
    @Resource
    private EntityRegistFeignClient entityRegistFeignClient;

    @Override
    public void doRegist(RegistParam param) {
        entityRegistFeignClient.register(param);
    }

    @Override
    public SupportTypeEnum getSupportType() {
        return SupportTypeEnum.FEIGN;
    }
}
