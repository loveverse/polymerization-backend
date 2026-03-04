package com.lunara.iam.app.service.impl;

import org.apache.commons.collections4.CollectionUtils;
import com.lunara.core.base.BaseConstants;
import com.lunara.iam.app.service.DocTypeDimensionAssignService;
import com.lunara.iam.domain.entity.DocTypeDimension;
import com.lunara.iam.domain.repository.DocTypeDimensionRepository;
import com.lunara.iam.domain.repository.SecGrpDclDimRepository;
import com.lunara.iam.infra.constant.Constants;
import com.lunara.mybatis.domian.Condition;
import com.lunara.mybatis.util.Sqls;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author qingsheng.chen@hand-china.com 2019-07-02 14:36
 */
@Service
public class DocTypeDimensionAssignServiceImpl implements DocTypeDimensionAssignService {
    private final DocTypeDimensionRepository docTypeDimensionRepository;

    @Autowired
    private SecGrpDclDimRepository secGrpDclDimRepository;

    @Autowired
    public DocTypeDimensionAssignServiceImpl(DocTypeDimensionRepository docTypeDimensionRepository) {
        this.docTypeDimensionRepository = docTypeDimensionRepository;
    }

    @Override
    public List<DocTypeDimension> listRoleAssign(long roleId, long tenantId) {
        return docTypeDimensionRepository.listBizDocTypeDimension(tenantId);
    }

    @Override
    public List<DocTypeDimension> listUserAssign(long userId, long tenantId) {
        return docTypeDimensionRepository.listBizDocTypeDimension(tenantId);
    }

    @Override
    public List<DocTypeDimension> listSecGrpAssign(long secGrpId) {
        Set<String> authTypeCodes = secGrpDclDimRepository.listSecGrpAssignedAuthTypeCode(secGrpId);
        return listDimension(authTypeCodes);
    }

    private List<DocTypeDimension> listDimension(Set<String> authTypeCodes) {
        if (CollectionUtils.isNotEmpty(authTypeCodes)) {
            List<DocTypeDimension> docTypeDimensions = docTypeDimensionRepository
                    .listDocTypeDimensionBydimensionCodes(new ArrayList<>(authTypeCodes));


            return docTypeDimensions.stream()
                    .sorted(Comparator.comparing(DocTypeDimension::getOrderSeq)
                            .thenComparing(DocTypeDimension::getDimensionId))
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

}
