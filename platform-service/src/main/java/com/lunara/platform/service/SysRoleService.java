package com.lunara.platform.service;

import com.lunara.auth.dto.SetRoleMenuDTO;
import com.lunara.auth.dto.SysRoleDTO;
import com.lunara.auth.dto.SysRolePageDTO;
import com.lunara.auth.vo.SysRoleVO;
import com.lunara.core.dto.PageResult;

import java.util.List;

/**
 * @author love
 * @since 2025/5/17 20:02
 */
public interface SysRoleService {

    void createRole(SysRoleDTO roleDto);

    void deleteRoles(List<Long> ids);

    void updateRole(SysRoleDTO sysRoleDto);

    List<SysRoleVO> getRoleList(Integer status);

    List<SysRoleVO> findRoleListByUserId(Long userId);

    PageResult<SysRoleVO> getRolePage(SysRolePageDTO sysRolePageDTO);


    List<SysRoleVO> roleListByRoleIds(List<Long> roleIds);

    SysRoleVO getMenuTreeByRoleId(Long roleId);

    void updateRolePermissions(SetRoleMenuDTO roleMenuDTO);
}
