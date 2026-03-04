package com.lunara.iam.infra.repository.impl;

import com.lunara.iam.domain.entity.DocTypePermission;
import com.lunara.iam.domain.repository.DocTypePermissionRepository;
import com.lunara.iam.infra.mapper.DocTypePermissionMapper;
import com.lunara.mybatis.base.impl.BaseRepositoryImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author qingsheng.chen@hand-china.com 2019-07-05 09:20
 */
@Component
public class DocTypePermissionRepositoryImpl extends BaseRepositoryImpl<DocTypePermission> implements DocTypePermissionRepository {
    private DocTypePermissionMapper docTypePermissionMapper;

    @Autowired
    public DocTypePermissionRepositoryImpl(DocTypePermissionMapper docTypePermissionMapper) {
        this.docTypePermissionMapper = docTypePermissionMapper;
    }

    @Override
    public List<DocTypePermission> listPermission(Long tenantId, Long docTypeId) {
        return docTypePermissionMapper.listPermission(tenantId, docTypeId);
    }

    @Override
    public List<DocTypePermission> listPermissionNotAssociated() {
        return docTypePermissionMapper.listPermissionNotAssociated();
    }
}
