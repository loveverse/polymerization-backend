package com.lunara.boot.oauth.strategy;

import com.lunara.boot.oauth.domain.entity.BaseUser;
import com.lunara.boot.oauth.policy.PasswordPolicyMap;

/**
 * @author wuguokai
 */
public interface PasswordStrategy {

    <T> T validate(PasswordPolicyMap policyMap, BaseUser user, String password);

    String getType();

    Object parseConfig(Object value);
}
