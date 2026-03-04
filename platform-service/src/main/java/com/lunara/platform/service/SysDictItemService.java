package com.lunara.platform.service;

import com.lunara.auth.dto.SysDictItemDTO;
import com.lunara.auth.vo.DictCollectionVO;

import java.util.List;

/**
 * @author love
 * @since 2025/5/22 17:21
 */
public interface SysDictItemService {
    void createDictItem(SysDictItemDTO sysDictDto);

    void deleteDictItem(Long id);

    void updateDictItem(SysDictItemDTO sysDictDto);

    List<SysDictItemDTO> queryDictItemList(Long dictId);

    DictCollectionVO queryDictItemsByModuleId(Long moduleId);
}
