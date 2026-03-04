package com.lunara.platform.service;

import com.lunara.auth.entity.SysUserRole;

import java.util.List;

/**
 * @author love
 * @since 2025/5/27 17:49
 */
public interface SysUserRoleService {
    List<SysUserRole> getUserRoles(List<Long> userIds);
}
