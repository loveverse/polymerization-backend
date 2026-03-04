package com.lunara.boot.oauth.infra.repository.impl;

import com.lunara.boot.oauth.domain.entity.BasePasswordHistory;
import com.lunara.boot.oauth.domain.repository.BasePasswordHistoryRepository;
import com.lunara.mybatis.base.impl.BaseRepositoryImpl;
import com.lunara.mybatis.common.Criteria;
import com.lunara.mybatis.common.query.SortType;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 *
 * @author bojiangzhou 2019/08/06
 */
@Component
public class BasePasswordHistoryRepositoryImpl extends BaseRepositoryImpl<BasePasswordHistory> implements BasePasswordHistoryRepository {

    @Override
    public List<String> selectUserHistoryPassword(Long userId) {
        BasePasswordHistory params = new BasePasswordHistory();
        params.setUserId(userId);
        List<BasePasswordHistory> histories = selectOptional(params, new Criteria()
                .where(BasePasswordHistory.FIELD_USER_ID)
                .sort(BasePasswordHistory.FIELD_ID, SortType.DESC)
        );
        return histories.stream().map(BasePasswordHistory::getPassword).collect(Collectors.toList());
    }
}
