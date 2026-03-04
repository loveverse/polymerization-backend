package com.lunara.iam.domain.service.pwdpolicy;

import com.lunara.core.observer.Observer;
import com.lunara.iam.domain.entity.PasswordPolicy;

/**
 * 密码策略更新观察者
 *
 * @author bojiangzhou 2020/07/13
 */
public interface PasswordPolicyObserver extends Observer<PasswordPolicy> {
}
