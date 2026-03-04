package com.lunara.oauth.infra.repository.impl;


import com.lunara.mybatis.base.impl.BaseRepositoryImpl;
import com.lunara.oauth.domain.entity.AuditLogin;
import com.lunara.oauth.domain.repository.AuditLoginRepository;
import org.springframework.stereotype.Component;

/**
 * 登录日志审计 资源库实现
 *
 * @author xingxing.wu@hand-china.com 2018-12-26 15:17:47
 */
@Component
public class AuditLoginRepositoryImpl extends BaseRepositoryImpl<AuditLogin> implements AuditLoginRepository {

  
}
