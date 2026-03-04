package com.lunara.iam.domain.service.authdata.impl;

import com.lunara.iam.domain.repository.AuthDataRepository;
import com.lunara.iam.domain.service.authdata.AbstractAuthDataProvider;
import com.lunara.iam.domain.service.authdata.condition.AuthDataCondition;
import com.lunara.iam.domain.service.authdata.vo.AuthDataVo;
import com.lunara.iam.infra.constant.Constants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import jakarta.annotation.Nonnull;
import java.util.List;

/**
 * 库存组织权限数据提供器
 *
 * @author bo.he02@hand-china.com 2020/05/26 13:55
 */
@Component
public class InvOrgAuthDataProvider extends AbstractAuthDataProvider {

    @Autowired
    public InvOrgAuthDataProvider(AuthDataRepository authDataRepository) {
        super(authDataRepository);
    }

    @Override
    public String getAuthorityTypeCode() {
        return Constants.AUTHORITY_TYPE_CODE.INVORG;
    }

    @Override
    public List<AuthDataVo> findAuthData(@Nonnull String authorityTypeCode, @Nonnull AuthDataCondition authDataCondition) {
        return this.singleAuthDataVo(this.getAuthDataRepository().queryInvOrgDataSourceInfo(authDataCondition));
    }
}
