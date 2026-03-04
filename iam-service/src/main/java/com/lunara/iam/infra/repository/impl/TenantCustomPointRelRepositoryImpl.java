package com.lunara.iam.infra.repository.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.lunara.iam.domain.entity.TenantCustomPoint;
import com.lunara.iam.domain.repository.TenantCustomPointRelRepository;
import com.lunara.iam.infra.mapper.TenantCustomPointMapper;
import com.lunara.mybatis.base.impl.BaseRepositoryImpl;

/**
 * 租户客户化端点关系 资源库实现
 *
 * @author bojiangzhou 2019-12-12 11:40:55
 */
@Component
public class TenantCustomPointRelRepositoryImpl extends BaseRepositoryImpl<TenantCustomPoint> implements TenantCustomPointRelRepository {

    @Autowired
    private TenantCustomPointMapper tenantCustomPointMapper;

    @Override
    public List<TenantCustomPoint> selectByPointCode(String customPointCode) {
        return tenantCustomPointMapper.selectByPointCode(customPointCode);
    }
}
