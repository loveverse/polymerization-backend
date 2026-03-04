package com.lunara.iam.infra.repository.impl;

import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Component;

import com.lunara.iam.domain.entity.TenantPermission;
import com.lunara.iam.domain.repository.TenantPermissionRepository;
import com.lunara.mybatis.base.impl.BaseRepositoryImpl;
import com.lunara.mybatis.domian.Condition;
import com.lunara.mybatis.util.Sqls;

/**
 * 租户权限 资源库实现
 *
 * @author KAIBING.JIANG@HAND-CHINA.COM 2019-11-28
 */
@Component
public class TenantPermissionRepositoryImpl extends BaseRepositoryImpl<TenantPermission>
                implements TenantPermissionRepository {

    @Override
    public void removeByPermissionIds(Set<Long> permissionIds) {
        List<TenantPermission> tps = selectByCondition(Condition.builder(TenantPermission.class)
                        .where(Sqls.custom().andIn(TenantPermission.FIELD_PERMISSION_ID, permissionIds)).build());
        batchDelete(tps);
    }

}
