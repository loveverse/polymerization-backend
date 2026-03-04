package com.lunara.boot.imported.infra.repository.impl;

import io.choerodon.core.domain.Page;
import io.choerodon.mybatis.pagehelper.PageHelper;
import io.choerodon.mybatis.pagehelper.domain.PageRequest;
import com.lunara.boot.imported.domain.entity.Import;
import com.lunara.boot.imported.domain.repository.ImportRepository;
import com.lunara.boot.imported.infra.mapper.ImportMapper;
import com.lunara.boot.imported.infra.redis.AmountRedis;
import com.lunara.redis.RedisHelper;
import com.lunara.mybatis.base.impl.BaseRepositoryImpl;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * 资源库实现
 *
 * @author shuangfei.zhu@hand-china.com 2018-12-19 14:57:57
 */
@Component
public class ImportRepositoryImpl extends BaseRepositoryImpl<Import> implements ImportRepository {

    @Resource
    private ImportMapper importMapper;
    @Resource
    private RedisHelper redisHelper;

    @Override
    public Page<Import> pageImportHistory(Long tenantId, String templateCode, Date creationDateFrom, Date creationDateTo, PageRequest pageRequest) {
        return PageHelper.doPageAndSort(pageRequest, () -> importMapper.listImport(tenantId, templateCode, creationDateFrom, creationDateTo));
    }

    @Override
    public Import getStatus(String batch) {
        Import im = selectOne(new Import().setBatch(batch));
        if (im != null) {
            // 获取就绪数量
            Integer ready = AmountRedis.getReady(redisHelper, batch);
            im.setReady(ready);
            // 获取导入总数
            Integer count = AmountRedis.getCount(redisHelper, batch);
            im.setCount(count);
        }
        return im;
    }
}
