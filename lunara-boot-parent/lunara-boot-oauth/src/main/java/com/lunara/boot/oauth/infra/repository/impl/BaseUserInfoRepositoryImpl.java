package com.lunara.boot.oauth.infra.repository.impl;

import com.lunara.boot.oauth.domain.entity.BaseUserInfo;
import com.lunara.boot.oauth.domain.repository.BaseUserInfoRepository;
import com.lunara.mybatis.base.impl.BaseRepositoryImpl;
import org.springframework.stereotype.Component;

/**
 *
 * @author bojiangzhou 2019/08/06
 */
@Component
public class BaseUserInfoRepositoryImpl extends BaseRepositoryImpl<BaseUserInfo> implements BaseUserInfoRepository {

}
