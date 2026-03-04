package io.choerodon.core.oauth;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;

import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 定制的clientDetail对象，添加了组织ID
 *
 * @author wuguokai
 */
@Data
@NoArgsConstructor
public class CustomClientDetails implements Serializable {
    @Serial
    private static final long serialVersionUID = 4647677232738772939L;


    /**
     * 兼容猪齿鱼魔改之后的ID
     */
    private Long id;

    private Long organizationId;

    /**
     * currentRoleId : 当前角色Id
     */
    private Long currentRoleId;

    /**
     * currentTenantId : 当前租户，如果切换租户，该ID为切换租户后的租户ID
     */
    private Long currentTenantId;

    /**
     * roleIds : 当前可选角色ID
     */
    private List<Long> roleIds;

    /**
     * tenantIds: 当前可选租户
     */
    private List<Long> tenantIds;

    /**
     * 时区
     */
    private String timeZone;

    /**
     * 接口加密标识
     */
    private Integer apiEncryptFlag;
    /**
     * api防重放标识
     */
    private Integer apiReplayFlag;
    /**
     * additionalInformation : 附加信息
     */
    private Map<String, Object> additionalInformation;

    /**
     * authorities : 权限
     */
    private Collection<GrantedAuthority> authorities;

    /**
     * OAuth2 clientId，String 类型，与规范对齐
     */
    private String clientId;

    private Instant clientIdIssuedAt;
    private String clientSecret;
    private Instant clientSecretExpiresAt;
    private String clientName;
    private Set<ClientAuthenticationMethod> clientAuthenticationMethods;
    private Set<AuthorizationGrantType> authorizationGrantTypes;
    private Set<String> redirectUris;
    private Set<String> postLogoutRedirectUris;
    private Set<String> scopes;

    private RegisteredClient registeredClient;


    public CustomClientDetails(String clientId) {
        this.clientId = clientId;
    }

    public static CustomClientDetails from(RegisteredClient registeredClient) {
        CustomClientDetails details = new CustomClientDetails(registeredClient.getClientId());
        details.registeredClient = registeredClient;
        details.clientSecret = registeredClient.getClientSecret();
        details.clientAuthenticationMethods = registeredClient.getClientAuthenticationMethods();
        details.authorizationGrantTypes = registeredClient.getAuthorizationGrantTypes();
        details.redirectUris = registeredClient.getRedirectUris();
        details.scopes = registeredClient.getScopes();
        return details;
    }

}
