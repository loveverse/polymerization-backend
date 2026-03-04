package com.lunara.boot.oauth.domain.repository;

import com.lunara.boot.oauth.domain.entity.BasePasswordHistory;
import com.lunara.mybatis.base.BaseRepository;

import java.util.List;

/**
 *
 * @author bojiangzhou 2019/08/06
 */
public interface BasePasswordHistoryRepository extends BaseRepository<BasePasswordHistory> {

    List<String> selectUserHistoryPassword(Long userId);

}
