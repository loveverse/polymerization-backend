package com.lunara.iam.api.dto;

import com.lunara.starter.keyencrypt.core.Encrypt;

/**
 * 租户角色关系
 *
 * @author bojiangzhou 2019/07/18
 */
public class TenantRoleDTO {

    private Long tenantId;
    @Encrypt
    private Long roleId;
    private Integer defaultFlag;

    public Long getTenantId() {
        return tenantId;
    }

    public void setTenantId(Long tenantId) {
        this.tenantId = tenantId;
    }

    public Long getRoleId() {
        return roleId;
    }

    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }

    public Integer getDefaultFlag() {
        return defaultFlag;
    }

    public void setDefaultFlag(Integer defaultFlag) {
        this.defaultFlag = defaultFlag;
    }
}
