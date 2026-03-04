package com.lunara.iam.infra.repository.impl;

import com.lunara.iam.domain.entity.DocTypeAuthDim;
import com.lunara.iam.domain.repository.DocTypeAuthDimRepository;
import com.lunara.iam.infra.mapper.DocTypeAuthDimMapper;
import com.lunara.mybatis.base.impl.BaseRepositoryImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 单据类型权限维度定义 资源库实现
 *
 * @author min.wang01@hand-china.com 2018-08-08 19:55:53
 */
@Component
public class DocTypeAuthDimRepositoryImpl extends BaseRepositoryImpl<DocTypeAuthDim> implements DocTypeAuthDimRepository {

    @Autowired
    private DocTypeAuthDimMapper docTypeAuthDimMapper;

    @Override
    public List<DocTypeAuthDim> listAuthDim(Long tenantId, long docTypeId) {
        return docTypeAuthDimMapper.listAuthDim(tenantId, docTypeId);
    }
}
