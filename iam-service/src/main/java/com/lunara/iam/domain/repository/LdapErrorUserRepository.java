package com.lunara.iam.domain.repository;

import io.choerodon.core.domain.Page;
import io.choerodon.mybatis.pagehelper.domain.PageRequest;

import com.lunara.iam.domain.entity.LdapErrorUser;
import com.lunara.mybatis.base.BaseRepository;

public interface LdapErrorUserRepository extends BaseRepository<LdapErrorUser> {

    Page<LdapErrorUser> pageLdapHistoryErrorUsers(PageRequest pageRequest, Long ldapHistoryId, LdapErrorUser ldapErrorUser);
}
