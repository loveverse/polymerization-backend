package com.lunara.iam.infra.repository.impl;

import org.springframework.stereotype.Component;

import com.lunara.iam.domain.entity.MemberRole;
import com.lunara.iam.domain.repository.MemberRoleRepository;
import com.lunara.iam.infra.constant.HiamMemberType;
import com.lunara.iam.infra.mapper.MemberRoleMapper;
import com.lunara.mybatis.base.impl.BaseRepositoryImpl;

/**
 * 用户角色关系资源库实现
 *
 * @author jiangzhou.bo@hand-china.com 2018/06/20 15:29
 */
@Component
public class MemberRoleRepositoryImpl extends BaseRepositoryImpl<MemberRole> implements MemberRoleRepository {

    private final MemberRoleMapper memberRoleMapper;

    public MemberRoleRepositoryImpl(MemberRoleMapper memberRoleMapper) {
        this.memberRoleMapper = memberRoleMapper;
    }

    @Override
    public MemberRole getByRoleIdAndMemberId(Long roleId, Long memberId, HiamMemberType memberType) {
        MemberRole memberRole = new MemberRole();
        memberRole.setRoleId(roleId);
        memberRole.setMemberId(memberId);
        memberRole.setMemberType(memberType.value());
        return memberRoleMapper.selectMemberRole(memberRole);
    }
}
