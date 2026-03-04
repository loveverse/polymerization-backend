package com.lunara.iam.infra.repository.impl;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import jakarta.annotation.Resource;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import io.choerodon.core.domain.Page;
import io.choerodon.mybatis.pagehelper.PageHelper;
import io.choerodon.mybatis.pagehelper.domain.PageRequest;

import com.lunara.iam.domain.entity.Label;
import com.lunara.iam.domain.repository.LabelRepository;
import com.lunara.iam.infra.mapper.LabelMapper;
import com.lunara.mybatis.base.impl.BaseRepositoryImpl;
import com.lunara.mybatis.domian.Condition;
import com.lunara.mybatis.util.Sqls;

/**
 * 资源库实现
 *
 * @author xiaoyu.zhao@hand-china.com 2020-02-25 14:22:16
 */
@Component
public class LabelRepositoryImpl extends BaseRepositoryImpl<Label> implements LabelRepository {

    @Resource
    private LabelMapper labelMapper;

    @Override
    public Page<Label> pageLabelList(PageRequest pageRequest, Label label) {
        return PageHelper.doPageAndSort(pageRequest, () -> labelMapper.pageLabelList(label));
    }

    @Override
    public Boolean validLabelUnique(Label label) {
        // 唯一性约束：name + type + fdLevel
        int count = selectCountByCondition(Condition.builder(Label.class)
                .andWhere(Sqls.custom()
                        .andEqualTo(Label.FIELD_NAME, label.getName())
                        .andEqualTo(Label.FIELD_TYPE, label.getType())
                        .andEqualTo(Label.FIELD_FD_LEVEL, label.getFdLevel())
                )
                .build());
        return count <= 0;
    }

    @Override
    public List<Label> getLabelListByType(String type) {
        if (StringUtils.isBlank(type)) {
            return Collections.emptyList();
        }

        return labelMapper.getLabelListByType(type);
    }

    @Override
    public Label findByNameAndType(String labelName, String labelType) {
        // 查询条件
        Label condition = new Label();
        condition.setName(labelName);
        condition.setType(labelType);

        // 查询数据并返回结果
        return this.selectOne(condition);
    }

    @Override
    public List<Label> getLabelListByTypeAndNames(String type, String[] labelName) {
        return labelMapper.getLabelListByTypeAndNames(type, labelName);
    }

    @Override
    public boolean containsTplRoleLabel(Set<Long> ids) {
        return labelMapper.countRoleTplLabel(ids) > 0;
    }
}
