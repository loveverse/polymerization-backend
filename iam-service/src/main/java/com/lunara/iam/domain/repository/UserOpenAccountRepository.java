package com.lunara.iam.domain.repository;

import java.util.List;

import com.lunara.iam.domain.entity.UserOpenAccount;
import com.lunara.mybatis.base.BaseRepository;

/**
 * @author jiaxu.cui@hand-china.com 2018/9/29 16:26
 */
public interface UserOpenAccountRepository extends BaseRepository<UserOpenAccount> {

    List<UserOpenAccount> selectOpenAppAndBindUser(String username);
}
