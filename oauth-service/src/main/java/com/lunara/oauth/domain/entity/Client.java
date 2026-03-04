package com.lunara.oauth.domain.entity;

import io.choerodon.mybatis.annotation.ModifyAudit;
import io.choerodon.mybatis.annotation.VersionAudit;
import io.choerodon.mybatis.domain.AuditDomain;
import com.lunara.oauth.domain.vo.Role;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 客户端
 *
 * @author bojiangzhou 2019/05/28
 */
@EqualsAndHashCode(callSuper = true)
@ModifyAudit
@VersionAudit
@Data
@Table(name = "oauth_client")
public class Client extends AuditDomain implements Serializable {
    @Serial
    private static final long serialVersionUID = -8770569494296714270L;

    @Id
    @GeneratedValue
    private Long id;
    private String name;
    private Long organizationId;
    private String resourceIds;
    private String secret;
    private String scope;
    private String authorizedGrantTypes;
    private String webServerRedirectUri;
    private Long accessTokenValidity;
    private Long refreshTokenValidity;
    private String additionalInformation;
    private String autoApprove;
    private Integer enabledFlag;
    private String accessRoles;
    private Integer pwdReplayFlag;
    @Column(name = "time_zone")
    private String clientTimeZone;

    //
    // user info
    // ------------------------------------------------------------------------------
    @Transient
    private Long userId;
    @Transient
    private String realName;
    @Transient
    private String email;
    @Transient
    private String timeZone;
    @Transient
    private String language;
    @Transient
    private Boolean isAdmin;
    @Transient
    private List<Role> roles;
}
