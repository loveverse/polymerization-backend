package com.lunara.oauth.domain.repository;

import com.lunara.mybatis.base.BaseRepository;
import com.lunara.oauth.domain.entity.UserOpenAccount;

import java.util.List;

/**
 *
 * @author bojiangzhou 2019/09/01
 */
public interface UserOpenAccountRepository extends BaseRepository<UserOpenAccount> {


    List<String> selectUsernameByOpenId(String openAppCode, String openId);

    List<String> selectUsernameByUnionId(String openAppCode, String unionId);

    List<UserOpenAccount> selectOpenAccountByUsername(String openAppCode, String username);

    UserOpenAccount selectOpenAccount(String openAppCode, String username);
}
