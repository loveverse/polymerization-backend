package com.lunara.boot.platform.entity.service;

import com.lunara.boot.platform.entity.dto.RegistParam;
import com.lunara.boot.platform.entity.dto.SupportTypeEnum;

/**
 * description
 *
 * @author xingxing.wu@hand-china.com 2019/07/17 21:01
 */
public interface EntityRegisterExecutor {
    void doRegist( RegistParam param);
    SupportTypeEnum getSupportType();

}
