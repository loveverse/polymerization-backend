package com.lunara.oauth.domain.entity;

import io.choerodon.mybatis.annotation.ModifyAudit;
import io.choerodon.mybatis.annotation.VersionAudit;
import io.choerodon.mybatis.domain.AuditDomain;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serial;
import java.io.Serializable;

/**
 *
 * @author bojiangzhou 2019/09/01
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ModifyAudit
@VersionAudit
@Table(name = "hiam_user_open_account")
public class UserOpenAccount extends AuditDomain implements Serializable {
    @Serial
    private static final long serialVersionUID = -5925250911874624340L;

    @Id
    @GeneratedValue
    private Long openAccountId;
    private String username;
    private String openId;
    private String unionId;
    private String openName;
    private String imageUrl;
    private String openAppCode;
    private Long tenantId;
}
