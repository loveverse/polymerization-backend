package com.lunara.platform.service;

import com.lunara.auth.dto.SysDictDTO;

import java.util.List;

/**
 * @author love
 * @since 2025/5/22 16:31
 */
public interface SysDictService {
    void createDict(SysDictDTO sysDictDto);

    void deleteDict(Long id);

    void updateDict(SysDictDTO sysDictDto);

    List<SysDictDTO> getDictList();

}
