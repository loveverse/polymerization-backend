package com.lunara.boot.oauth.domain.entity;

import lombok.Getter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serial;
import java.io.Serializable;

/**
 * @author bojiangzhou 2019/08/07
 */
@Getter
@Table(name = "oauth_client")
public class BaseClient implements Serializable {
    @Serial
    private static final long serialVersionUID = -7910344880213292366L;

    @Id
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
    private String timeZone;
    private Integer apiEncryptFlag;
    private Integer apiReplayFlag;

    public void setId(Long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setOrganizationId(Long organizationId) {
        this.organizationId = organizationId;
    }

    public void setResourceIds(String resourceIds) {
        this.resourceIds = resourceIds;
    }

    public void setSecret(String secret) {
        this.secret = secret;
    }

    public void setScope(String scope) {
        this.scope = scope;
    }

    public void setAuthorizedGrantTypes(String authorizedGrantTypes) {
        this.authorizedGrantTypes = authorizedGrantTypes;
    }

    public void setWebServerRedirectUri(String webServerRedirectUri) {
        this.webServerRedirectUri = webServerRedirectUri;
    }

    public void setAccessTokenValidity(Long accessTokenValidity) {
        this.accessTokenValidity = accessTokenValidity;
    }

    public void setRefreshTokenValidity(Long refreshTokenValidity) {
        this.refreshTokenValidity = refreshTokenValidity;
    }

    public void setAdditionalInformation(String additionalInformation) {
        this.additionalInformation = additionalInformation;
    }

    public void setAutoApprove(String autoApprove) {
        this.autoApprove = autoApprove;
    }

    public void setEnabledFlag(Integer enabledFlag) {
        this.enabledFlag = enabledFlag;
    }

    public BaseClient setAccessRoles(String accessRoles) {
        this.accessRoles = accessRoles;
        return this;
    }

    public BaseClient setPwdReplayFlag(Integer pwdReplayFlag) {
        this.pwdReplayFlag = pwdReplayFlag;
        return this;
    }

    public BaseClient setTimeZone(String timeZone) {
        this.timeZone = timeZone;
        return this;
    }

    public BaseClient setApiEncryptFlag(Integer apiEncryptFlag) {
        this.apiEncryptFlag = apiEncryptFlag;
        return this;
    }

    public BaseClient setApiReplayFlag(Integer apiReplayFlag) {
        this.apiReplayFlag = apiReplayFlag;
        return this;
    }
}
