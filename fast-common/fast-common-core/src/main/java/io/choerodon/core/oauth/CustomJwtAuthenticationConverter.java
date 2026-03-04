package io.choerodon.core.oauth;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author root
 * @since 2026/3/2 9:50
 */
@Slf4j
public class CustomJwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private static final String USER_ID = "userId";
    private static final String ORGANIZATION_ID = "organizationId";
    private static final String TENANT_ID = "tenantId";
    private static final String TENANT_NUM = "tenantNum";
    private static final String TENANT_IDS = "tenantIds";
    private static final String REAL_NAME = "realName";
    private static final String IMAGE_URL = "imageUrl";
    private static final String ROLE_ID = "roleId";
    private static final String ROLE_IDS = "roleIds";
    private static final String SITE_ROLE_IDS = "siteRoleIds";
    private static final String TENANT_ROLE_IDS = "tenantRoleIds";
    private static final String ROLE_MERGE_FLAG = "roleMergeFlag";
    private static final String ROLE_LABELS = "roleLabels";
    private static final String CLIENT_ID = "clientId";
    private static final String CURRENT_ROLE_ID = "currentRoleId";
    private static final String CURRENT_TENANT_ID = "currentTenantId";
    private static final String ADDITION_INFO = "additionInfo";
    private static final String ADDITION_INFO_MEANING = "additionInfoMeaning";
    private static final String API_ENCRYPT_FLAG = "apiEncryptFlag";
    private static final String API_REPLAY_FLAG = "apiReplayFlag";

    /**
     * 核心入口：根据 JWT claims 分发到 User 或 Client 解析
     */
    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        Map<String, Object> claims = jwt.getClaims();

        // 含 userId → 用户令牌
        if (claims.containsKey(USER_ID)) {
            CustomUserDetails userDetails = convertUser(jwt, claims);
            JwtAuthenticationToken jwtAuthenticationToken = new JwtAuthenticationToken(jwt, userDetails.getAuthorities());
            jwtAuthenticationToken.setDetails(userDetails);
            return new CustomJwtAuthenticationToken(jwt, userDetails.getAuthorities(), userDetails);
        }

        // 不含 userId → 客户端令牌，authorities 来自 scope
        CustomClientDetails clientDetails = convertClient(jwt, claims);
        Collection<GrantedAuthority> authorities = extractScopeAuthorities(claims);
        clientDetails.setAuthorities(authorities);
        return new CustomJwtAuthenticationToken(jwt, authorities, clientDetails);
    }

    // ----------------------------------------------------------------
    //  User 解析
    // ----------------------------------------------------------------

    public static CustomUserDetails convertUser(Jwt jwt, Map<String, Object> claims) {
        String username = jwt.getSubject();
        String userType = toStr(claims.get("userType"));

        CustomUserDetails user = new CustomUserDetails(username, "unknown", userType, List.of());

        user.setUserId(toLong(claims.get(USER_ID)));
        user.setOrganizationId(toLong(claims.get(ORGANIZATION_ID)));
        user.setTenantId(toLong(claims.get(TENANT_ID)));
        user.setTenantNum(toStr(claims.get(TENANT_NUM)));
        user.setLanguage(toStr(claims.get("language")));
        user.setTimeZone(toStr(claims.get("timeZone")));
        user.setEmail(toStr(claims.get("email")));
        user.setIsAdmin((Boolean) claims.get("admin"));
        user.setRealName(toStr(claims.get(REAL_NAME)));
        user.setImageUrl(toStr(claims.get(IMAGE_URL)));
        user.setRoleMergeFlag(toBoolean(claims.get(ROLE_MERGE_FLAG)));

        if (claims.get(ROLE_ID) != null) {
            user.setRoleId(toLong(claims.get(ROLE_ID)));
        }
        user.setRoleIds(toLongList(claims.get(ROLE_IDS)));
        user.setSiteRoleIds(toLongList(claims.get(SITE_ROLE_IDS)));
        user.setTenantRoleIds(toLongList(claims.get(TENANT_ROLE_IDS)));
        user.setTenantIds(toLongList(claims.get(TENANT_IDS)));

        if (claims.get(ROLE_LABELS) instanceof Collection<?> labels) {
            user.setRoleLabels(labels.stream().map(String::valueOf).collect(Collectors.toSet()));
        }

        // 用户令牌中可能携带 client 信息
        if (claims.get(CLIENT_ID) != null) {
            user.setClientId(toLong(claims.get(CLIENT_ID)));
            user.setClientName(toStr(claims.get("clientName")));
            user.setClientAccessTokenValiditySeconds(toInt(claims.get("clientAccessTokenValiditySeconds")));
            user.setClientRefreshTokenValiditySeconds(toInt(claims.get("clientRefreshTokenValiditySeconds")));
            user.setClientAuthorizedGrantTypes(toStringCollection(claims.get("clientAuthorizedGrantTypes")));
            user.setClientAutoApproveScopes(toStringCollection(claims.get("clientAutoApproveScopes")));
            user.setClientRegisteredRedirectUri(toStringCollection(claims.get("clientRegisteredRedirectUri")));
            user.setClientResourceIds(toStringCollection(claims.get("clientResourceIds")));
            user.setClientScope(toStringCollection(claims.get("clientScope")));
        } else if (claims.get("clientName") != null) {
            user.setClientName(toStr(claims.get("clientName")));
        }

        if (claims.get(API_ENCRYPT_FLAG) != null) {
            user.setApiEncryptFlag(toInt(claims.get(API_ENCRYPT_FLAG)));
        }
        if (claims.get(API_REPLAY_FLAG) != null) {
            user.setApiReplayFlag(toInt(claims.get(API_REPLAY_FLAG)));
        }

        safeSetMap(claims.get(ADDITION_INFO), user::setAdditionInfo, ADDITION_INFO);
        safeSetMap(claims.get(ADDITION_INFO_MEANING), user::setAdditionInfoMeaning, ADDITION_INFO_MEANING);

        return user;
    }

    // ----------------------------------------------------------------
    //  Client 解析
    // ----------------------------------------------------------------

    public static CustomClientDetails convertClient(Jwt jwt, Map<String, Object> claims) {
        CustomClientDetails client = new CustomClientDetails(jwt.getSubject());

        if (claims.get(ORGANIZATION_ID) != null) {
            client.setOrganizationId(toLong(claims.get(ORGANIZATION_ID)));
        }
        if (claims.get(CURRENT_ROLE_ID) != null) {
            client.setCurrentRoleId(toLong(claims.get(CURRENT_ROLE_ID)));
        }
        if (claims.get(CURRENT_TENANT_ID) != null) {
            client.setCurrentTenantId(toLong(claims.get(CURRENT_TENANT_ID)));
        }
        client.setRoleIds(toLongList(claims.get(ROLE_IDS)));
        client.setTenantIds(toLongList(claims.get(TENANT_IDS)));

        if (claims.get(API_ENCRYPT_FLAG) != null) {
            client.setApiEncryptFlag(toInt(claims.get(API_ENCRYPT_FLAG)));
        }
        if (claims.get(API_REPLAY_FLAG) != null) {
            client.setApiReplayFlag(toInt(claims.get(API_REPLAY_FLAG)));
        }

        safeSetMap(claims.get(ADDITION_INFO), client::setAdditionalInformation, ADDITION_INFO);

        return client;
    }

    // ----------------------------------------------------------------
    //  scope → GrantedAuthority（客户端令牌权限来源）
    // ----------------------------------------------------------------

    private static Collection<GrantedAuthority> extractScopeAuthorities(Map<String, Object> claims) {
        Object scope = claims.get("scope");
        if (scope instanceof List<?> scopes) {
            return scopes.stream()
                    .map(s -> new SimpleGrantedAuthority("SCOPE_" + s))
                    .collect(Collectors.toList());
        }
        if (scope instanceof String scopeStr) {
            return Arrays.stream(scopeStr.split(" "))
                    .filter(s -> !s.isBlank())
                    .map(s -> new SimpleGrantedAuthority("SCOPE_" + s))
                    .collect(Collectors.toList());
        }
        return List.of();
    }

    // ----------------------------------------------------------------
    //  类型转换工具
    // ----------------------------------------------------------------

    private static Long toLong(Object val) {
        return val == null ? null : Long.parseLong(String.valueOf(val));
    }

    private static String toStr(Object val) {
        return val == null ? null : String.valueOf(val);
    }

    private static Boolean toBoolean(Object val) {
        return val != null && Boolean.parseBoolean(String.valueOf(val));
    }

    private static Integer toInt(Object val) {
        return val == null ? null : Integer.parseInt(String.valueOf(val));
    }

    private static List<Long> toLongList(Object val) {
        if (val instanceof List<?> list) {
            return list.stream().map(item -> Long.valueOf(String.valueOf(item))).collect(Collectors.toList());
        }
        return List.of();
    }

    private static Collection<String> toStringCollection(Object val) {
        if (val instanceof Collection<?> col) {
            return col.stream().map(String::valueOf).collect(Collectors.toList());
        }
        return List.of();
    }

    @SuppressWarnings("unchecked")
    private static void safeSetMap(Object val, java.util.function.Consumer<Map> setter, String fieldName) {
        if (val == null) return;
        try {
            if (val instanceof Map<?, ?> map) {
                setter.accept((Map<String, Object>) map);
            }
        } catch (Exception e) {
            log.warn("parse {} error", fieldName, e);
        }
    }
}
