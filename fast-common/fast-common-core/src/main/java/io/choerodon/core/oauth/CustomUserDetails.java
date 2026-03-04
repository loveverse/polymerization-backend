package io.choerodon.core.oauth;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.lunara.core.user.UserType;
import lombok.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.util.CollectionUtils;

import java.io.Serial;
import java.io.Serializable;
import java.util.*;

/**
 * 定制的userDetail对象
 *
 * @author wuguokai
 * @author Eugen
 */

@Getter
@Setter
@ToString
@EqualsAndHashCode(callSuper = true)
@Slf4j
public class CustomUserDetails extends User implements Serializable {
    @Serial
    private static final long serialVersionUID = -3762281463683847665L;

    private Long userId;

    private String realName;

    private String email;

    private String timeZone;

    private String language;

    private String userType;

    /**
     * roleId : 当前角色Id
     */
    private Long roleId;
    /**
     * 角色标签
     */
    private Set<String> roleLabels;

    /**
     * roleIds : 当前可选角色ID
     */
    private List<Long> roleIds;

    /**
     * 平台级可选角色 ID
     */
    private List<Long> siteRoleIds;

    /**
     * 租户级可选角色 ID
     */
    private List<Long> tenantRoleIds;

    /**
     * 角色合并标记
     */
    private Boolean roleMergeFlag;

    /**
     * tenantId : 当前租户，如果和用户切换租户，该ID为切换租户后的租户ID
     */
    private Long tenantId;
    /**
     * 当前租户的租户编码
     */
    private String tenantNum;
    /**
     * tenantIds: 当前可选租户
     */
    private List<Long> tenantIds;

    /**
     * 用户头像
     */
    private String imageUrl;

    /**
     * 用户所属租户，不会随着用户选择的租户变化
     */
    private Long organizationId;

    private Boolean isAdmin;

    private Long clientId;

    private String clientName;

    private Set<String> clientAuthorizedGrantTypes;

    private Set<String> clientResourceIds;

    private Set<String> clientScope;

    private Set<String> clientRegisteredRedirectUri;

    private Integer clientAccessTokenValiditySeconds;

    private Integer clientRefreshTokenValiditySeconds;

    private Set<String> clientAutoApproveScopes;

    private Map<String, Object> additionInfo;
    private Map<String, Object> additionInfoMeaning;

    /**
     * 接口加密标识
     */
    private Integer apiEncryptFlag;
                /**
     * api防重放标识
     */
    private Integer apiReplayFlag;

    public CustomUserDetails(String username,
                             String password,
                             String userType,
                             Collection<? extends GrantedAuthority> authorities) {
        super(username, password, authorities);
        this.userType = userType;
    }

    public CustomUserDetails(String username,
                             String password,
                             Collection<? extends GrantedAuthority> authorities) {
        this(username, password, UserType.DEFAULT_USER_TYPE, authorities);
    }

    public CustomUserDetails(@JsonProperty("username") String username,
                             @JsonProperty("password") String password) {
        this(username, password, UserType.DEFAULT_USER_TYPE, Collections.emptyList());
    }

    @JsonCreator
    public CustomUserDetails(@JsonProperty("username") String username,
                             @JsonProperty("password") String password,
                             @JsonProperty("userType") String userType) {
        this(username, password, userType, Collections.emptyList());
    }

    /**
     * @return 获取合并角色列表
     */
    public List<Long> roleMergeIds() {
        if (isRoleMergeFlag()) {
            if (!CollectionUtils.isEmpty(siteRoleIds) && siteRoleIds.contains(roleId)) {
                return siteRoleIds;
            }
            if (!CollectionUtils.isEmpty(tenantRoleIds) && tenantRoleIds.contains(roleId)) {
                return tenantRoleIds;
            }
            log.error("The current role is not in any of the optional role lists");
        }
        return Collections.singletonList(roleId);
    }


    public boolean isRoleMergeFlag() {
        return Boolean.TRUE.equals(roleMergeFlag);
    }


    public CustomUserDetails addAdditionInfo(String key, Object value) {
        if (this.additionInfo == null) {
            this.additionInfo = new HashMap<>();
        }
        this.additionInfo.put(key, value);
        return this;
    }


    public Object readAdditionInfo(String key) {
        if (this.additionInfo == null) {
            return null;
        }
        return this.additionInfo.get(key);
    }

    public CustomUserDetails addAdditionMeaning(String key, String meaning) {
        if (this.additionInfoMeaning == null) {
            this.additionInfoMeaning = new HashMap<>();
        }
        this.additionInfoMeaning.put(key, meaning);
        return this;
    }


    public Object readAdditionInfoMeaning(String key) {
        if (this.additionInfoMeaning == null) {
            return null;
        }
        return this.additionInfoMeaning.get(key);
    }

    public CustomUserDetails removeAdditionInfo(String key) {
        if (this.additionInfo != null) {
            this.additionInfo.remove(key);
        }
        if (this.additionInfoMeaning != null) {
            this.additionInfoMeaning.remove(key);
        }
        return this;
    }

    public CustomUserDetails removeAdditionInfos(Collection<String> keys) {
        if (!CollectionUtils.isEmpty(keys)) {
            keys.forEach(this::removeAdditionInfo);
        }
        return this;
    }



    public void setClientAuthorizedGrantTypes(Collection<String> clientAuthorizedGrantTypes) {
        this.clientAuthorizedGrantTypes = clientAuthorizedGrantTypes == null ? Collections
                .<String>emptySet() : new LinkedHashSet<String>(clientAuthorizedGrantTypes);
    }


    public void setClientResourceIds(Collection<String> clientResourceIds) {
        this.clientResourceIds = clientResourceIds == null ? Collections
                .<String>emptySet() : new LinkedHashSet<String>(clientResourceIds);
    }


    public void setClientScope(Collection<String> clientScope) {
        this.clientScope = clientScope == null ? Collections.<String>emptySet()
                : new LinkedHashSet<String>(clientScope);
    }


    public void setClientRegisteredRedirectUri(Collection<String> clientRegisteredRedirectUri) {
        this.clientRegisteredRedirectUri = clientRegisteredRedirectUri == null ? null
                : new LinkedHashSet<String>(clientRegisteredRedirectUri);
    }


    public void setClientAutoApproveScopes(Collection<String> clientAutoApproveScopes) {
        this.clientAutoApproveScopes = clientAutoApproveScopes == null ? null
                : new LinkedHashSet<String>(clientAutoApproveScopes);
    }
}
