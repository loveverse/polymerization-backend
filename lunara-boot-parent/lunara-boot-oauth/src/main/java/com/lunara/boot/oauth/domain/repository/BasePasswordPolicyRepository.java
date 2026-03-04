package com.lunara.boot.oauth.domain.repository;

import com.lunara.boot.oauth.domain.entity.BasePasswordPolicy;
import com.lunara.mybatis.base.BaseRepository;

import java.util.List;

/**
 *
 * @author bojiangzhou 2019/08/06
 */
public interface BasePasswordPolicyRepository extends BaseRepository<BasePasswordPolicy> {

    /**
     * 查询租户的密码策略
     *
     * @param tenantId 租户ID
     */
    BasePasswordPolicy selectPasswordPolicy(Long tenantId);

    /**
     * 缓存密码策略
     * @param basePasswordPolicy 密码策略
     */
    void savePasswordPolicy(BasePasswordPolicy basePasswordPolicy);

    /**
     * 批量缓存密码策略
     */
    void batchSavePasswordPolicy(List<BasePasswordPolicy> basePasswordPolicyList);

}
