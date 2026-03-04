package com.lunara.platform.service;

import com.lunara.auth.dto.SysUserDTO;
import com.lunara.auth.dto.SysUserPageDTO;
import com.lunara.auth.vo.ImportExcelVO;
import com.lunara.auth.vo.SysUserVO;
import com.lunara.auth.vo.UserAuthorityInfoVO;
import com.lunara.core.dto.PageResult;


import java.util.List;

/**
 * @author love
 * @since 2025/5/19 18:00
 */
public interface SysUserService {
    void createUser(SysUserDTO sysUserReqDTO);

    void deleteUsers(List<Long> ids);

    void updateUser(SysUserDTO sysUserReqDTO);

    List<SysUserVO> queryUserList();

    PageResult<SysUserVO> getUserPage(SysUserPageDTO sysUserPageDTO);

    SysUserVO getUserInfo(Long id);

    UserAuthorityInfoVO getUserAuthorityInfo(Long id);

    ImportExcelVO importUser(List<SysUserVO> sysUserVOS, Boolean updateSupport);
}
