package com.lunara.platform.service;

import com.lunara.auth.dto.SysModuleDTO;

import java.util.List;

/**
 * @author love
 * @since 2025/5/23 15:38
 */
public interface SysModuleService  {
    void createModule(SysModuleDTO sysModuleReqDTO);

    void deleteModule(Long id);

    void updateModule(SysModuleDTO sysModuleReqDTO);

    List<SysModuleDTO> getModuleList();
}
