package com.lunara.iam.app.service.impl;

import java.util.Map;

import org.apache.commons.lang3.exception.ExceptionUtils;
import com.lunara.boot.scheduler.infra.annotation.JobHandler;
import com.lunara.boot.scheduler.infra.enums.ReturnT;
import com.lunara.boot.scheduler.infra.handler.IJobHandler;
import com.lunara.boot.scheduler.infra.tool.SchedulerTool;
import com.lunara.iam.domain.service.ldap.LdapSyncConfigDomainService;
import com.lunara.iam.infra.constant.Constants;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * LDAP用户同步定时任务
 *
 * @author yuqing.zhang@hand-china.com 2020/05/08 14:34
 */
@JobHandler(Constants.LdapSyncJobHandler.LDAP_SYNC)
public class LdapSyncJob implements IJobHandler {

    @Autowired
    private LdapSyncConfigDomainService ldapSyncConfigDomainService;

    @Override
    public ReturnT execute(Map<String, String> map, SchedulerTool tool) {
        try {
            Long ldapSyncConfigId = Long.parseLong(map.get("ldapSyncConfigId"));
            tool.info("ldapSyncJob starting: ldapSyncConfigId=" + ldapSyncConfigId);
            ldapSyncConfigDomainService.syncLdap(ldapSyncConfigId);
            tool.info("ldapSyncJob succeed");
        } catch (Exception e) {
            tool.error(ExceptionUtils.getStackTrace(e));
            return ReturnT.FAILURE;
        }
        return ReturnT.SUCCESS;
    }
}
