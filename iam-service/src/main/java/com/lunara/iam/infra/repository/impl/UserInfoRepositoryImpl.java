package com.lunara.iam.infra.repository.impl;

import org.springframework.stereotype.Component;

import com.lunara.iam.domain.entity.UserInfo;
import com.lunara.iam.domain.repository.UserInfoRepository;
import com.lunara.mybatis.base.impl.BaseRepositoryImpl;

/**
 * 用户信息仓库实现
 *
 * @author bergturing 2020/08/25 15:06
 */
@Component
public class UserInfoRepositoryImpl extends BaseRepositoryImpl<UserInfo> implements UserInfoRepository {

}
