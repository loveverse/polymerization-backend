package com.lunara.iam.domain.repository;

import io.choerodon.core.domain.Page;
import io.choerodon.mybatis.pagehelper.domain.PageRequest;

import com.lunara.iam.domain.entity.LdapHistory;
import com.lunara.mybatis.base.BaseRepository;

public interface LdapHistoryRepository extends BaseRepository<LdapHistory> {

    LdapHistory queryLatestHistory(Long ldapId);

    Page<LdapHistory> pageLdapHistories(PageRequest pageRequest, Long ldapId);

}
