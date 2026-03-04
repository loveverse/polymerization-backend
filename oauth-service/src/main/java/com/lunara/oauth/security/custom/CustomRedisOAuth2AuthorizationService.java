package com.lunara.oauth.security.custom;

import com.lunara.oauth.security.util.LoginUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.apache.commons.lang3.StringUtils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.core.OAuth2RefreshToken;
import org.springframework.security.oauth2.server.authorization.OAuth2Authorization;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;

import org.springframework.session.SessionRepository;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * 基于 Redis 的 OAuth2AuthorizationService
 * 精确迁移自 CustomRedisTokenStore，移除 spring-security-oauth2 依赖
 * <p>
 * ⚠️ 注意：新旧版 Redis 数据结构不兼容，需全量切换，不支持灰度
 * 原因：旧版 list 存 token 字符串值，新版 list 存 authorizationId
 * <p>
 * key 对照：
 * access:{token}              → access:{token}                     存 authorizationId
 * auth:{token}                → id:{id}                            存完整 OAuth2Authorization
 * auth_to_access:{authKey}    → key:{authKey}                      存 authorizationId
 * refresh:{token}             → refresh:{token}                    存 authorizationId
 * refresh_auth:{token}        → （合并入 id:{id}，不再单独存）
 * refresh_to_access:{refresh} → r2a:{refresh}                      存 accessTokenValue
 * access_to_refresh:{access}  → a2r:{access}                       存 refreshTokenValue
 * uname_to_access:{k}         → uname:{clientId:username}          存 authorizationId List（Web端）
 * uname_to_access_app:{k}     → uname_app:{clientId:username}      存 authorizationId List（App端）
 * lname_to_access:{name}      → lname:{loginName}                  存 authorizationId List（Web端）
 * lname_to_access_app:{name}  → lname_app:{loginName}              存 authorizationId List（App端）
 * access_to_session:{token}   → session:{token}                    存 sessionId
 * offline_access:{token}      → offline:{token}                    存 tokenValue
 *
 * @author bojiangzhou (original CustomRedisTokenStore)
 * @updated 迁移至 Spring Authorization Server 1.x
 */
public class CustomRedisOAuth2AuthorizationService implements OAuth2AuthorizationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(CustomRedisOAuth2AuthorizationService.class);

    // ----------------------------------------------------------------
    //  Redis key 前缀（对应旧版常量，前缀改为 oauth2: 命名空间）
    // ----------------------------------------------------------------
    private static final String ACCESS = "oauth2:access:";       // 旧：access:
    private static final String ID = "oauth2:id:";           // 旧：auth:
    private static final String KEY = "oauth2:key:";          // 旧：auth_to_access:
    private static final String REFRESH = "oauth2:refresh:";      // 旧：refresh:
    private static final String R2A = "oauth2:r2a:";          // 旧：refresh_to_access:
    private static final String A2R = "oauth2:a2r:";          // 旧：access_to_refresh:
    private static final String UNAME = "oauth2:uname:";        // 旧：uname_to_access:
    private static final String UNAME_APP = "oauth2:uname_app:";    // 旧：uname_to_access_app:
    private static final String LNAME = "oauth2:lname:";        // 旧：lname_to_access:
    private static final String LNAME_APP = "oauth2:lname_app:";    // 旧：lname_to_access_app:
    private static final String SESSION = "oauth2:session:";      // 旧：access_to_session:
    private static final String OFFLINE = "oauth2:offline:";      // 旧：offline_access:
    private static final String STATE = "oauth2:state:";        // 新增

    private static final long REMOVED_ACCESS_EXPIRED_SECONDS = 12 * 3600L; // 对应旧版同名常量
    private static final long STATE_EXPIRE_SECONDS = 600L;

    // 分段锁（对应旧版 DefaultTokenServices.cacheKeyLocks，防并发重复签发）
    private static final int SEGMENT_COUNT = 8;
    private final List<ReentrantLock> segmentLocks = IntStream.range(0, SEGMENT_COUNT)
            .mapToObj(i -> new ReentrantLock())
            .toList();

    private final RedisTemplate<String, Object> redisTemplate;
    private final LoginUtil loginUtil;
    private final SessionRepository<?> sessionRepository;
    private final boolean accessTokenAutoRenewal;

    private Duration defaultAccessTokenTtl = Duration.ofHours(12);
    private Duration defaultRefreshTokenTtl = Duration.ofDays(30);

    public CustomRedisOAuth2AuthorizationService(RedisTemplate<String, Object> redisTemplate,
                                                 LoginUtil loginUtil,
                                                 SessionRepository<?> sessionRepository,
                                                 boolean accessTokenAutoRenewal) {
        this.redisTemplate = redisTemplate;
        this.loginUtil = loginUtil;
        this.sessionRepository = sessionRepository;
        this.accessTokenAutoRenewal = accessTokenAutoRenewal;
    }

    // ================================================================
    //  OAuth2AuthorizationService 接口实现
    // ================================================================

    /**
     * 保存 Authorization
     * 对应旧版：storeAccessToken + storeRefreshToken
     */
    @Override
    public void save(OAuth2Authorization authorization) {
        Assert.notNull(authorization, "authorization cannot be null");

        // 分段锁防并发重复签发（对应旧版 DefaultTokenServices.cacheKeyLocks）
        String principalName = authorization.getPrincipalName();
        ReentrantLock lock = segmentLocks.get(Math.abs(principalName.hashCode()) % SEGMENT_COUNT);
        lock.lock();
        try {
            doSave(authorization);
        } finally {
            lock.unlock();
        }
    }

    private void doSave(OAuth2Authorization authorization) {
        OAuth2Authorization.Token<OAuth2AccessToken> accessTokenObj = authorization.getToken(OAuth2AccessToken.class);
        OAuth2Authorization.Token<OAuth2RefreshToken> refreshTokenObj = authorization.getToken(OAuth2RefreshToken.class);

        long accessTtl = resolveAccessTtl(authorization);
        long refreshTtl = resolveRefreshTtl(authorization);

        // 1. 按 id 存储完整 Authorization（对应旧版 AUTH key 存 OAuth2Authentication + REFRESH_AUTH key）
        redisTemplate.opsForValue().set(ID + authorization.getId(), authorization, accessTtl, TimeUnit.SECONDS);

        if (accessTokenObj != null) {
            String tokenValue = accessTokenObj.getToken().getTokenValue();

            // 2. access token → id 索引（对应旧版 ACCESS key）
            redisTemplate.opsForValue().set(ACCESS + tokenValue, authorization.getId(), accessTtl, TimeUnit.SECONDS);

            // 3. authKey 去重索引（对应旧版 AUTH_TO_ACCESS key）
            redisTemplate.opsForValue().set(KEY + buildAuthKey(authorization), authorization.getId(), accessTtl, TimeUnit.SECONDS);

            // 4. 用户 token list（对应旧版 rPush uKeyBytes / lKeyBytes）
            if (!isClientOnly(authorization)) {
                boolean isMobile = loginUtil.isMobileDeviceLogin(authorization);
                String unameKey = (isMobile ? UNAME_APP : UNAME) + buildApprovalKey(authorization);
                String lnameKey = (isMobile ? LNAME_APP : LNAME) + authorization.getPrincipalName();

                redisTemplate.opsForList().rightPush(unameKey, authorization.getId());
                redisTemplate.expire(unameKey, accessTtl, TimeUnit.SECONDS);
                redisTemplate.opsForList().rightPush(lnameKey, authorization.getId());
                redisTemplate.expire(lnameKey, accessTtl, TimeUnit.SECONDS);
            }

            // 5. Session 绑定（对应旧版 ACCESS_TO_SESSION + session.setMaxInactiveInterval）
            bindSession(tokenValue, accessTtl);

            // 6. access ↔ refresh 双向索引（对应旧版 REFRESH_TO_ACCESS + ACCESS_TO_REFRESH）
            if (refreshTokenObj != null) {
                String refreshValue = refreshTokenObj.getToken().getTokenValue();
                redisTemplate.opsForValue().set(R2A + refreshValue, tokenValue, refreshTtl, TimeUnit.SECONDS);
                redisTemplate.opsForValue().set(A2R + tokenValue, refreshValue, refreshTtl, TimeUnit.SECONDS);
            }
        }

        // 7. refresh token → id 索引（对应旧版 REFRESH key + REFRESH_AUTH key）
        if (refreshTokenObj != null) {
            redisTemplate.opsForValue().set(
                    REFRESH + refreshTokenObj.getToken().getTokenValue(),
                    authorization.getId(), refreshTtl, TimeUnit.SECONDS);
        }

        // 8. state 索引（授权码流程，旧版无）
        String state = authorization.getAttribute("state");
        if (org.springframework.util.StringUtils.hasText(state)) {
            redisTemplate.opsForValue().set(STATE + state, authorization.getId(), STATE_EXPIRE_SECONDS, TimeUnit.SECONDS);
        }

        LOGGER.debug("Saved authorization principal={}, id={}", authorization.getPrincipalName(), authorization.getId());
    }

    /**
     * 删除 Authorization
     * 对应旧版：removeAccessToken(String) + removeRefreshToken(String)
     * <p>
     * 旧版 removeAccessToken 注释：Don't remove the refresh token - it's up to the caller
     * 新版统一在 remove() 中一并清理，因为 OAuth2AuthorizationService 语义是整条记录
     */
    @Override
    public void remove(OAuth2Authorization authorization) {
        Assert.notNull(authorization, "authorization cannot be null");

        // 1. 删除主体（对应旧版 del AUTH key）
        redisTemplate.delete(ID + authorization.getId());

        OAuth2Authorization.Token<OAuth2AccessToken> accessTokenObj = authorization.getToken(OAuth2AccessToken.class);
        if (accessTokenObj != null) {
            String tokenValue = accessTokenObj.getToken().getTokenValue();

            // 2. 删除 access token 相关索引（对应旧版 del ACCESS + ACCESS_TO_REFRESH）
            redisTemplate.delete(ACCESS + tokenValue);
            redisTemplate.delete(A2R + tokenValue);

            // 3. 删除 authKey 索引（对应旧版 del AUTH_TO_ACCESS）
            redisTemplate.delete(KEY + buildAuthKey(authorization));

            // 4. 清理 Session（对应旧版 sessionRepository.deleteById）
            Object sessionId = redisTemplate.opsForValue().get(SESSION + tokenValue);
            if (sessionId instanceof String sid && org.springframework.util.StringUtils.hasText(sid)) {
                try {
                    sessionRepository.deleteById(sid);
                } catch (Exception e) {
                    LOGGER.warn("Delete session {} failed: {}", sid, e.getMessage());
                }
            }
            redisTemplate.delete(SESSION + tokenValue);

            // 5. 从用户 token list 中移除（对应旧版 lRem uKeyBytes + lKeyBytes）
            if (!isClientOnly(authorization)) {
                boolean isMobile = loginUtil.isMobileDeviceLogin(authorization);
                String unameKey = (isMobile ? UNAME_APP : UNAME) + buildApprovalKey(authorization);
                String lnameKey = (isMobile ? LNAME_APP : LNAME) + authorization.getPrincipalName();
                redisTemplate.opsForList().remove(unameKey, 1, authorization.getId());
                redisTemplate.opsForList().remove(lnameKey, 1, authorization.getId());
            }
        }

        // 6. 删除 refresh token 相关索引（对应旧版 removeRefreshToken: del REFRESH + REFRESH_AUTH + R2A + A2R）
        OAuth2Authorization.Token<OAuth2RefreshToken> refreshTokenObj = authorization.getToken(OAuth2RefreshToken.class);
        if (refreshTokenObj != null) {
            String refreshValue = refreshTokenObj.getToken().getTokenValue();
            redisTemplate.delete(REFRESH + refreshValue);
            redisTemplate.delete(R2A + refreshValue);
        }

        LOGGER.debug("Removed authorization id={}", authorization.getId());
    }

    /**
     * 对应旧版：readAuthentication(String)
     */
    @Override
    public OAuth2Authorization findById(String id) {
        Assert.notNull(id, "id cannot be null");
        return (OAuth2Authorization) redisTemplate.opsForValue().get(ID + id);
    }

    /**
     * 按 token 查询，含自动续期
     * 对应旧版：loadAuthentication + readAccessToken + readRefreshToken + renewalAccessToken
     */
    @Override
    public OAuth2Authorization findByToken(String token, OAuth2TokenType tokenType) {
        Assert.notNull(token, "token cannot be null");

        String id = null;
        if (tokenType == null || OAuth2TokenType.ACCESS_TOKEN.equals(tokenType)) {
            id = (String) redisTemplate.opsForValue().get(ACCESS + token);
        }
        if (id == null && (tokenType == null || OAuth2TokenType.REFRESH_TOKEN.equals(tokenType))) {
            id = (String) redisTemplate.opsForValue().get(REFRESH + token);
        }
        if (id == null && tokenType == null) {
            id = (String) redisTemplate.opsForValue().get(STATE + token);
        }
        if (id == null) return null;

        OAuth2Authorization authorization = findById(id);

        // 自动续期（对应旧版 renewalAccessToken）
        if (authorization != null && OAuth2TokenType.ACCESS_TOKEN.equals(tokenType)) {
            authorization = renewalAccessToken(authorization);
        }

        return authorization;
    }

    // ================================================================
    //  业务扩展方法（精确对应旧版 CustomRedisTokenStore 扩展 public 方法）
    // ================================================================

    /**
     * 判断是否允许多设备登录，不允许则删除其它的 token
     * 对应旧版：singleLoginController(OAuth2Authentication)
     */
    public void singleLoginController(OAuth2Authorization authorization) {
        if (isClientOnly(authorization)) return;
        if (!loginUtil.isWebSingleLogin(authorization) && !loginUtil.isAppSingleLogin(authorization)) return;

        // 对应旧版：extractKey + AUTH_TO_ACCESS 取当前 token
        OAuth2Authorization.Token<OAuth2AccessToken> cur = authorization.getToken(OAuth2AccessToken.class);
        String curTokenValue = cur != null ? cur.getToken().getTokenValue() : "";

        // 对应旧版：findTokensByClientIdAndUserName(clientId, username, authentication)
        Set<String> tokens = findTokensByClientIdAndUserName(
                authorization.getRegisteredClientId(),
                authorization.getPrincipalName(),
                authorization);

        tokens.forEach(token -> {
            if (!StringUtils.equals(curTokenValue, token)) {
                LOGGER.debug("Single login: evicting token for principal={}", authorization.getPrincipalName());
                saveOfflineAccessToken(token);      // 对应旧版 saveOfflineAccessToken
                removeAccessTokenByValue(token);    // 对应旧版 removeAccessToken(token)
            }
        });
    }

    /**
     * 判断踢下线的 access_token 是否存在
     * 对应旧版：existsOfflineAccessToken(String)
     */
    public boolean existsOfflineAccessToken(String token) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(OFFLINE + token));
    }

    /**
     * 踢下线时保存移除的 access_token
     * 对应旧版：saveOfflineAccessToken(String)
     */
    public void saveOfflineAccessToken(String token) {
        redisTemplate.opsForValue().set(OFFLINE + token, token, REMOVED_ACCESS_EXPIRED_SECONDS, TimeUnit.SECONDS);
    }

    /**
     * 按 loginName 移除所有 token（web + app）
     * 对应旧版：removeAccessTokenByLoginName(String loginName)
     */
    public void removeAccessTokenByLoginName(String loginName) {
        Assert.isTrue(StringUtils.isNotBlank(loginName), "loginName should not be null.");
        removeAccessTokenBySourceKey(LNAME + loginName);
        removeAccessTokenBySourceKey(LNAME_APP + loginName);
    }

    /**
     * 按 clientId + loginName 移除所有 token
     * 对应旧版：removeAccessTokenByLoginName(String clientId, String loginName)
     */
    public void removeAccessTokenByLoginName(String clientId, String loginName) {
        Assert.isTrue(StringUtils.isNotBlank(clientId), "clientId should not be null.");
        Assert.isTrue(StringUtils.isNotBlank(loginName), "loginName should not be null.");
        removeAccessTokenBySourceKey(UNAME + buildApprovalKey(clientId, loginName));
        removeAccessTokenBySourceKey(UNAME_APP + buildApprovalKey(clientId, loginName));
    }

    /**
     * 按 loginName 查询所有 token 值
     * 对应旧版：findTokenValuesByLoginName(String)
     * <p>
     * 旧版 list 直接存 token 字符串，新版存 authorizationId，需多一步 findById
     */
    public Collection<String> findTokenValuesByLoginName(String loginName) {
        if (StringUtils.isEmpty(loginName)) return Collections.emptyList();
        Set<String> tokenValues = new HashSet<>();
        collectTokenValues(LNAME + loginName, tokenValues);
        collectTokenValues(LNAME_APP + loginName, tokenValues);
        return tokenValues;
    }

    /**
     * 按 clientId + userName 查询 token 值集合（区分移动/Web 端）
     * 对应旧版：findTokensByClientIdAndUserName(clientId, userName, OAuth2Authentication) → Set<String>
     */
    public Set<String> findTokensByClientIdAndUserName(String clientId, String userName,
                                                       OAuth2Authorization authorization) {
        boolean isMobile = loginUtil.isMobileDeviceLogin(authorization);
        String listKey = (isMobile ? UNAME_APP : UNAME) + buildApprovalKey(clientId, userName);

        List<Object> ids = redisTemplate.opsForList().range(listKey, 0, -1);
        if (CollectionUtils.isEmpty(ids)) return Collections.emptySet();

        Set<String> tokenValues = new HashSet<>(ids.size());
        for (Object id : ids) {
            OAuth2Authorization auth = findById((String) id);
            if (auth == null) continue;
            OAuth2Authorization.Token<OAuth2AccessToken> t = auth.getToken(OAuth2AccessToken.class);
            if (t != null) tokenValues.add(t.getToken().getTokenValue());
        }
        return tokenValues;
    }

    /**
     * 按 access token 值精确删除（对应旧版 removeAccessToken(String tokenValue)）
     * 注意：旧版 removeAccessToken 不删除 refresh token，此处保持相同语义
     */
    public void removeAccessTokenByValue(String tokenValue) {
        String id = (String) redisTemplate.opsForValue().get(ACCESS + tokenValue);
        if (id == null) return;
        OAuth2Authorization authorization = findById(id);
        if (authorization == null) return;

        redisTemplate.delete(ID + id);
        redisTemplate.delete(ACCESS + tokenValue);
        redisTemplate.delete(A2R + tokenValue);
        redisTemplate.delete(KEY + buildAuthKey(authorization));

        // 清理 Session
        Object sessionId = redisTemplate.opsForValue().get(SESSION + tokenValue);
        if (sessionId instanceof String sid && org.springframework.util.StringUtils.hasText(sid)) {
            try {
                sessionRepository.deleteById(sid);
            } catch (Exception e) {
                LOGGER.warn("Delete session {} failed: {}", sid, e.getMessage());
            }
        }
        redisTemplate.delete(SESSION + tokenValue);

        // 清理用户 token list
        if (!isClientOnly(authorization)) {
            boolean isMobile = loginUtil.isMobileDeviceLogin(authorization);
            String unameKey = (isMobile ? UNAME_APP : UNAME) + buildApprovalKey(authorization);
            String lnameKey = (isMobile ? LNAME_APP : LNAME) + authorization.getPrincipalName();
            redisTemplate.opsForList().remove(unameKey, 1, id);
            redisTemplate.opsForList().remove(lnameKey, 1, id);
        }
        // 注意：refresh token 不在此处删除，与旧版语义一致
    }

    /**
     * 按 refresh token 值删除关联的 access token
     * 对应旧版：removeAccessTokenUsingRefreshToken(String refreshToken)
     */
    public void removeAccessTokenUsingRefreshToken(String refreshToken) {
        String accessTokenValue = (String) redisTemplate.opsForValue().get(R2A + refreshToken);
        redisTemplate.delete(R2A + refreshToken);
        if (org.springframework.util.StringUtils.hasText(accessTokenValue)) {
            removeAccessTokenByValue(accessTokenValue);
        }
    }

    // ================================================================
    //  内部实现
    // ================================================================

    /**
     * 自动续期
     * 对应旧版：renewalAccessToken(OAuth2AccessToken, OAuth2Authentication, int accessTokenValiditySeconds)
     * <p>
     * 旧版逻辑还原：
     * 1. !accessTokenAutoRenewal → 直接返回
     * 2. refresh token 已过期 → 不续期
     * 3. accessTokenValiditySeconds > 0（即开启了无操作下线）：
     * a. refresh token 未过期 && accessTokenAutoRenewal → 更新 access token 过期时间（set 新值）
     * b. 刷新 ACCESS / AUTH / AUTH_TO_ACCESS / UNAME / SESSION / LNAME 的 TTL
     * c. 更新 session.setMaxInactiveInterval
     */
    private OAuth2Authorization renewalAccessToken(OAuth2Authorization authorization) {
        if (!accessTokenAutoRenewal) return authorization;

        OAuth2Authorization.Token<OAuth2AccessToken> accessTokenObj = authorization.getToken(OAuth2AccessToken.class);
        OAuth2Authorization.Token<OAuth2RefreshToken> refreshTokenObj = authorization.getToken(OAuth2RefreshToken.class);

        if (accessTokenObj == null || accessTokenObj.getToken().getExpiresAt() == null) return authorization;

        // 对应旧版 refreshTokenExpired 判断
        boolean refreshTokenExpired = refreshTokenObj != null
                && refreshTokenObj.getToken().getExpiresAt() != null
                && refreshTokenObj.getToken().getExpiresAt().isBefore(Instant.now());
        if (refreshTokenExpired) return authorization;

        // 对应旧版 long seconds = accessTokenValiditySeconds（即 TTL 秒数）
        long accessTtl = resolveAccessTtl(authorization);
        if (accessTtl <= 0) return authorization;

        String tokenValue = accessTokenObj.getToken().getTokenValue();

        // 对应旧版：刷新所有相关 key 的 TTL
        redisTemplate.expire(ID + authorization.getId(), accessTtl, TimeUnit.SECONDS);
        redisTemplate.expire(ACCESS + tokenValue, accessTtl, TimeUnit.SECONDS);
        redisTemplate.expire(KEY + buildAuthKey(authorization), accessTtl, TimeUnit.SECONDS);

        if (!isClientOnly(authorization)) {
            boolean isMobile = loginUtil.isMobileDeviceLogin(authorization);
            String unameKey = (isMobile ? UNAME_APP : UNAME) + buildApprovalKey(authorization);
            String lnameKey = (isMobile ? LNAME_APP : LNAME) + authorization.getPrincipalName();
            redisTemplate.expire(unameKey, accessTtl, TimeUnit.SECONDS);
            redisTemplate.expire(lnameKey, accessTtl, TimeUnit.SECONDS);
        }

        redisTemplate.expire(SESSION + tokenValue, accessTtl, TimeUnit.SECONDS);

        LOGGER.debug("Auto-renewed token TTL, principal={}, ttl={}s", authorization.getPrincipalName(), accessTtl);

        // 对应旧版 session.setMaxInactiveInterval
        try {
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                HttpSession session = attrs.getRequest().getSession(false);
                if (session != null) {
                    session.setMaxInactiveInterval(
                            (int) Math.min(OauthAutoConfiguration.MAX_INACTIVE_INTERVAL_IN_SECONDS, accessTtl));
                }
            }
        } catch (Exception e) {
            LOGGER.debug("Update session maxInactiveInterval ignored: {}", e.getMessage());
        }

        return authorization;
    }

    /**
     * Session 绑定
     * 对应旧版 storeAccessToken 中 ACCESS_TO_SESSION 写入 + session.setMaxInactiveInterval
     */
    private void bindSession(String tokenValue, long ttl) {
        try {
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs == null) return;
            HttpServletRequest request = attrs.getRequest();
            HttpSession session = request.getSession(false);
            if (session != null) {
                redisTemplate.opsForValue().set(SESSION + tokenValue, session.getId(), ttl, TimeUnit.SECONDS);
                // 对应旧版 session.setMaxInactiveInterval
                if (accessTokenAutoRenewal) {
                    session.setMaxInactiveInterval(
                            (int) Math.min(OauthAutoConfiguration.MAX_INACTIVE_INTERVAL_IN_SECONDS, ttl));
                }
            }
        } catch (Exception e) {
            LOGGER.debug("bindSession ignored: {}", e.getMessage());
        }
    }

    /**
     * 批量删除某个 list key 下所有 authorization（含 refresh token）
     * 对应旧版：removeAccessTokenBySourceKey(String sourceKey)
     * <p>
     * 旧版：lPop → removeAccessToken(token) + removeRefreshToken(refreshToken)
     * 新版：range 全量读取 → remove（包含 access + refresh）→ delete list key
     */
    private void removeAccessTokenBySourceKey(String sourceKey) {
        List<Object> ids = redisTemplate.opsForList().range(sourceKey, 0, -1);
        if (!CollectionUtils.isEmpty(ids)) {
            for (Object id : ids) {
                OAuth2Authorization auth = findById((String) id);
                if (auth != null) remove(auth); // remove 同时清理 access + refresh
            }
        }
        redisTemplate.delete(sourceKey);
    }

    /**
     * 收集某个 list key 下的所有 access token 值
     * 旧版 list 直接存 token 字符串，新版存 authorizationId，此处多一步 findById
     */
    private void collectTokenValues(String listKey, Set<String> result) {
        List<Object> ids = redisTemplate.opsForList().range(listKey, 0, -1);
        if (CollectionUtils.isEmpty(ids)) return;
        for (Object id : ids) {
            OAuth2Authorization auth = findById((String) id);
            if (auth == null) continue;
            OAuth2Authorization.Token<OAuth2AccessToken> t = auth.getToken(OAuth2AccessToken.class);
            if (t != null) result.add(t.getToken().getTokenValue());
        }
    }

    // ================================================================
    //  工具方法
    // ================================================================

    /**
     * 是否为纯客户端令牌
     * 对应旧版：OAuth2Authentication.isClientOnly()
     * 与 CustomJwtAuthenticationConverter 保持一致：含 userId claim 则为用户令牌
     */
    private boolean isClientOnly(OAuth2Authorization authorization) {
        return authorization.getAttribute("userId") == null;
    }

    /**
     * 构建 authKey（对应旧版 authenticationKeyGenerator.extractKey → DefaultAuthenticationKeyGenerator）
     * DefaultAuthenticationKeyGenerator 格式：username + clientId + scope
     * 简化为：clientId:username（scope 变化由框架在 RegisteredClient 层管控）
     */
    private String buildAuthKey(OAuth2Authorization authorization) {
        return buildApprovalKey(
                authorization.getRegisteredClientId(),
                isClientOnly(authorization) ? "" : authorization.getPrincipalName()
        );
    }

    /**
     * 对应旧版：getApprovalKey(OAuth2Authentication)
     */
    private String buildApprovalKey(OAuth2Authorization authorization) {
        return buildApprovalKey(
                authorization.getRegisteredClientId(),
                isClientOnly(authorization) ? "" : authorization.getPrincipalName()
        );
    }

    /**
     * 对应旧版：getApprovalKey(String clientId, String userName)
     */
    private static String buildApprovalKey(String clientId, String userName) {
        return clientId + (StringUtils.isNotBlank(userName) ? ":" + userName : "");
    }

    private long resolveAccessTtl(OAuth2Authorization authorization) {
        OAuth2Authorization.Token<OAuth2AccessToken> t = authorization.getToken(OAuth2AccessToken.class);
        if (t != null && t.getToken().getExpiresAt() != null) {
            return Math.max(Instant.now().until(t.getToken().getExpiresAt(), ChronoUnit.SECONDS), 60L);
        }
        return defaultAccessTokenTtl.getSeconds();
    }

    private long resolveRefreshTtl(OAuth2Authorization authorization) {
        OAuth2Authorization.Token<OAuth2RefreshToken> t = authorization.getToken(OAuth2RefreshToken.class);
        if (t != null && t.getToken().getExpiresAt() != null) {
            return Math.max(Instant.now().until(t.getToken().getExpiresAt(), ChronoUnit.SECONDS), 60L);
        }
        return defaultRefreshTokenTtl.getSeconds();
    }

    // ================================================================
    //  配置方法
    // ================================================================

    public CustomRedisOAuth2AuthorizationService setDefaultAccessTokenTtl(Duration ttl) {
        this.defaultAccessTokenTtl = ttl;
        return this;
    }

    public CustomRedisOAuth2AuthorizationService setDefaultRefreshTokenTtl(Duration ttl) {
        this.defaultRefreshTokenTtl = ttl;
        return this;
    }
}