package com.lunara.iam.app.service.impl;

import java.io.IOException;
import java.util.Collections;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;

import io.choerodon.core.exception.CommonException;

import com.lunara.boot.imported.app.service.IDoImportService;
import com.lunara.boot.imported.infra.validator.annotation.ImportService;
import com.lunara.core.base.BaseConstants;
import com.lunara.iam.app.service.MemberRoleService;
import com.lunara.iam.domain.entity.MemberRole;
import com.lunara.iam.domain.service.UserRoleImportService;
import com.lunara.iam.infra.constant.Constants;

/**
 * @author jianbo.li@hand-china.com 2018/10/16
 */
@ImportService(templateCode = Constants.ImportTemplateCode.ROLE_TEMP)
public class RoleImportServiceImpl implements IDoImportService {
    @Autowired
    private MemberRoleService memberRoleService;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private UserRoleImportService userRoleImportService;

    @Override
    public Boolean doImport(String data) {

        //转实体
        MemberRole memberRole;
        try {
            memberRole = objectMapper.readValue(data, MemberRole.class);
        } catch (IOException e) {
            throw new CommonException(BaseConstants.ErrorCode.DATA_INVALID);
        }

        //参数校验以及转换
        userRoleImportService.checkAndInitMemberRole(memberRole);

        //创建角色
        memberRoleService.batchAssignMemberRole(Collections.singletonList(memberRole));

        return true;
    }
}
