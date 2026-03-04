package com.lunara.platform.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lunara.auth.entity.SysUserRole;
import com.lunara.auth.mapper.SysUserRoleMapper;
import com.lunara.auth.service.SysUserRoleService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author love
 * @since 2025/5/27 17:48
 */
@Service
public class SysUserRoleServiceImpl extends ServiceImpl<SysUserRoleMapper, SysUserRole> implements SysUserRoleService {
    @Override
    public List<SysUserRole> getUserRoles(List<Long> userIds) {
        return this.list(Wrappers.<SysUserRole>lambdaQuery().in(SysUserRole::getUserId, userIds));
    }
}
