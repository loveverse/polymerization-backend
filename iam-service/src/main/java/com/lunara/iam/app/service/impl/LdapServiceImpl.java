package com.lunara.iam.app.service.impl;

import com.lunara.boot.platform.encrypt.EncryptClient;
import com.lunara.core.base.BaseAppService;
import com.lunara.iam.api.dto.LdapAccountDTO;
import com.lunara.iam.api.dto.LdapConnectionDTO;
import com.lunara.iam.app.service.LdapService;
import com.lunara.iam.domain.entity.Ldap;
import com.lunara.iam.domain.entity.LdapHistory;
import com.lunara.iam.domain.entity.LdapSyncConfig;
import com.lunara.iam.domain.repository.LdapHistoryRepository;
import com.lunara.iam.domain.repository.LdapRepository;
import com.lunara.iam.domain.service.ldap.LdapConnectService;
import com.lunara.iam.domain.service.ldap.LdapSyncConfigDomainService;
import com.lunara.iam.domain.service.ldap.LdapSyncUserTask;
import com.lunara.iam.domain.service.ldap.LdapUserService;
import com.lunara.iam.domain.service.ldap.impl.LdapConnectServiceImpl;
import com.lunara.iam.infra.constant.Constants;
import com.lunara.iam.infra.constant.LdapSyncType;
import com.lunara.mybatis.helper.SecurityTokenHelper;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.Map;

import io.choerodon.core.exception.CommonException;

/**
 * Ldap 应用服务实现
 *
 * @author bojiangzhou 2019/08/02
 */
@Service
public class LdapServiceImpl extends BaseAppService implements LdapService {

    private LdapRepository ldapRepository;
    private LdapConnectService ldapConnectService;
    private LdapSyncUserTask ldapSyncUserTask;
    private LdapSyncUserTask.FinishFallback finishFallback;
    private LdapHistoryRepository ldapHistoryRepository;
    private EncryptClient encryptClient;
    private LdapUserService ldapUserService;
    private LdapSyncConfigDomainService ldapSyncConfigDomainService;

    public LdapServiceImpl(LdapRepository ldapRepository, LdapConnectService ldapConnectService,
                    LdapSyncUserTask ldapSyncUserTask, LdapSyncUserTask.FinishFallback finishFallback,
                    LdapHistoryRepository ldapHistoryRepository, EncryptClient encryptClient,
                    LdapUserService ldapUserService, LdapSyncConfigDomainService ldapSyncConfigDomainService) {
        this.ldapRepository = ldapRepository;
        this.ldapConnectService = ldapConnectService;
        this.ldapSyncUserTask = ldapSyncUserTask;
        this.finishFallback = finishFallback;
        this.ldapHistoryRepository = ldapHistoryRepository;
        this.encryptClient = encryptClient;
        this.ldapUserService = ldapUserService;
        this.ldapSyncConfigDomainService = ldapSyncConfigDomainService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Ldap create(Ldap ldap) {
        ldap.createValidate();
        // 密码解密
        ldap.setLdapPassword(encryptClient.decrypt(ldap.getLdapPassword()));
        ldapRepository.insertSelective(ldap);
        // 添加Ldap缓存
        ldapRepository.cacheLdap(ldap);
        return ldap;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Ldap ldap) {
        Ldap exist = ldapRepository.selectLdap(ldap.getOrganizationId(), ldap.getId());
        if (exist == null) {
            throw new CommonException(Constants.ErrorCode.LDAP_NOT_EXIST_EXCEPTION);
        }
        ldap.createValidate();
        // 密码解密
        ldap.setLdapPassword(encryptClient.decrypt(ldap.getLdapPassword()));
        ldapRepository.updateByPrimaryKey(ldap);
        // 更新Ldap缓存
        ldapRepository.cacheLdap(ldap);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Ldap ldap) {
        Ldap exist = ldapRepository.selectLdap(ldap.getOrganizationId(), ldap.getId());
        if (exist == null) {
            throw new CommonException(Constants.ErrorCode.LDAP_NOT_EXIST_EXCEPTION);
        }
        ldapRepository.deleteByPrimaryKey(ldap);
        // 删除Ldap缓存
        ldapRepository.deleteLdap(ldap);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void enableLdap(Ldap ldap) {
        Ldap exist = ldapRepository.selectLdap(ldap.getOrganizationId(), ldap.getId());
        if (exist == null) {
            throw new CommonException(Constants.ErrorCode.LDAP_NOT_EXIST_EXCEPTION);
        }
        ldap.setEnabled(true);
        ldapRepository.updateOptional(ldap, Ldap.FIELD_ENABLED);
        // 更新缓存
        ldapRepository.cacheLdap(ldap);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void disableLdap(Ldap ldap) {
        Ldap exist = ldapRepository.selectLdap(ldap.getOrganizationId(), ldap.getId());
        if (exist == null) {
            throw new CommonException(Constants.ErrorCode.LDAP_NOT_EXIST_EXCEPTION);
        }
        ldap.setEnabled(false);
        ldapRepository.updateOptional(ldap, Ldap.FIELD_ENABLED);
        // 删除缓存
        ldapRepository.deleteLdap(ldap);
    }

    @Override
    public LdapConnectionDTO testConnect(Long organizationId, Long ldapId, LdapAccountDTO ldapAccount) {
        Ldap ldap = ldapRepository.selectLdap(organizationId, ldapId);
        if (ldap == null) {
            throw new CommonException(Constants.ErrorCode.LDAP_NOT_EXIST_EXCEPTION);
        }
        ldap.setAccount(ldapAccount.getAccount());
        ldap.setLdapPassword(encryptClient.decrypt(ldapAccount.getLdapPassword()));
        return (LdapConnectionDTO) ldapConnectService.testConnect(ldap).get(LdapConnectServiceImpl.LDAP_CONNECTION_DTO);
    }

    @Override
    public void syncLdapUser(Long organizationId, Long ldapId) {
        Ldap ldap = ldapUserService.validateLdap(organizationId, ldapId);
        Map<String, Object> map = ldapUserService.validateLdapConnection(ldap);
        LdapTemplate ldapTemplate = (LdapTemplate) map.get(LdapConnectServiceImpl.LDAP_TEMPLATE);
        ldapSyncUserTask.syncLDAPUser(ldapTemplate, ldap, finishFallback, Constants.LdapHistorySyncType.M);
    }

    @Override
    public void stop(Long ldapId) {
        LdapHistory ldapHistory = ldapHistoryRepository.queryLatestHistory(ldapId);
        ldapHistory.setSyncEndTime(new Date(System.currentTimeMillis()));
        ldapHistoryRepository.updateOptional(ldapHistory, LdapHistory.FIELD_SYNC_END_TIME);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LdapSyncConfig saveLdapSyncUserConfig(Long tenantId, LdapSyncConfig ldapSyncConfig) {
        ldapSyncConfig.setSyncType(LdapSyncType.SYNC_USER.value());
        return saveLdapSyncConfig(tenantId, ldapSyncConfig);
    }

    @Override
    public LdapSyncConfig queryLdapSyncUserConfig(Long tenantId) {
        return ldapSyncConfigDomainService.queryLdapUserConfig(tenantId, LdapSyncType.SYNC_USER);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LdapSyncConfig saveLdapSyncLeaveConfig(Long tenantId, LdapSyncConfig ldapSyncConfig) {
        ldapSyncConfig.setSyncType(LdapSyncType.SYNC_LEAVE.value());
        return saveLdapSyncConfig(tenantId, ldapSyncConfig);
    }

    @Override
    public LdapSyncConfig queryLdapSyncLeaveConfig(Long tenantId) {
        return ldapSyncConfigDomainService.queryLdapUserConfig(tenantId, LdapSyncType.SYNC_LEAVE);
    }

    /**
     * 保存LDAP同步配置
     *
     * @param tenantId 租户ID
     * @param ldapSyncConfig LDAP同步配置
     * @return LdapSyncConfig
     */
    private LdapSyncConfig saveLdapSyncConfig(Long tenantId, LdapSyncConfig ldapSyncConfig) {
        validObject(ldapSyncConfig);
        if (ldapSyncConfig.getLdapSyncConfigId() == null) {
            return ldapSyncConfigDomainService.createLdapSyncConfig(tenantId, ldapSyncConfig);
        } else {
            SecurityTokenHelper.validToken(ldapSyncConfig);
            return ldapSyncConfigDomainService.updateLdapUserConfig(tenantId, ldapSyncConfig);
        }
    }
}
