package com.lunara.platform.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lunara.auth.entity.SysDict;
import com.lunara.auth.entity.SysDictItem;
import com.lunara.auth.mapper.SysDictItemMapper;
import com.lunara.auth.mapper.SysDictMapper;
import com.lunara.auth.dto.SysDictItemDTO;
import com.lunara.auth.vo.DictCollectionVO;
import com.lunara.auth.service.SysDictItemService;
import com.lunara.core.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author love
 * @since 2025/5/22 17:21
 */
@RequiredArgsConstructor
@Service
public class SysDictItemServiceImpl implements SysDictItemService {
    private final SysDictMapper sysDictMapper;
    private final SysDictItemMapper sysDictItemMapper;

    @Override
    public void createDictItem(SysDictItemDTO sysDictItemDTO) {
        SysDictItem sysDictItem = new SysDictItem();
        BeanUtils.copyProperties(sysDictItemDTO, sysDictItem);
        sysDictItemMapper.insert(sysDictItem);
    }

    @Override
    public void deleteDictItem(Long id) {
        sysDictItemMapper.deleteById(id);
    }

    @Override
    public void updateDictItem(SysDictItemDTO sysDictItemDTO) {
        SysDictItem data = sysDictItemMapper.selectById(sysDictItemDTO.getId());
        if (data == null) {
            throw new BadRequestException("不存在该字典项");
        }
        BeanUtils.copyProperties(sysDictItemDTO, data);
        sysDictItemMapper.updateById(data);
    }


    @Override
    public List<SysDictItemDTO> queryDictItemList(Long dictId) {
        List<SysDictItem> sysDictItemList = sysDictItemMapper.selectList(
                Wrappers.<SysDictItem>lambdaQuery().eq(dictId != null, SysDictItem::getDictId, dictId));
        return sysDictItemList.stream().map(item -> {
            SysDictItemDTO sysDictItemDTO = new SysDictItemDTO();
            BeanUtils.copyProperties(item, sysDictItemDTO);
            return sysDictItemDTO;
        }).sorted(Comparator.comparing(SysDictItemDTO::getSortOrder)).collect(Collectors.toList());
    }

    @Override
    public DictCollectionVO queryDictItemsByModuleId(Long moduleId) {
        List<SysDict> sysDictList = sysDictMapper.selectList(
                Wrappers.<SysDict>lambdaQuery().eq(moduleId != null, SysDict::getModuleId, moduleId));
        if (CollectionUtils.isEmpty(sysDictList)) {
            return new DictCollectionVO();
        }
        List<Long> dictIds = sysDictList.stream().map(SysDict::getId).collect(Collectors.toList());
        // 避免查询无效dictId
        List<SysDictItem> sysDictItemList = sysDictItemMapper.selectList(
                Wrappers.<SysDictItem>lambdaQuery().in(SysDictItem::getDictId, dictIds));

        Map<Long, List<SysDictItemDTO>> dictItemMap = sysDictItemList.stream().collect(
                Collectors.groupingBy(SysDictItem::getDictId, Collectors.mapping(item -> {
                    SysDictItemDTO sysDictItemDTO = new SysDictItemDTO();
                    BeanUtils.copyProperties(item, sysDictItemDTO);
                    return sysDictItemDTO;
                }, Collectors.toList())));

        DictCollectionVO dictCollectionVO = new DictCollectionVO();
        Map<String, List<SysDictItemDTO>> dictMap = new HashMap<>();
        Map<String, Map<String, Object>> dictKeyMap = new HashMap<>();
        sysDictList.forEach(dict -> {
            List<SysDictItemDTO> items = dictItemMap.getOrDefault(dict.getId(), Collections.emptyList());
            dictMap.put(dict.getDictValue(), items);
            Map<String, Object> itemMap = items.stream()
                    .collect(Collectors.toMap(
                            SysDictItemDTO::getDictItemValue,
                            SysDictItemDTO::getDictItemLabel,
                            (existing, replacement) -> existing)); // 防止出现重复键
            dictKeyMap.put(dict.getDictValue(), itemMap);
        });
        dictCollectionVO.setDictMap(dictMap);
        dictCollectionVO.setDictKeyMap(dictKeyMap);
        return dictCollectionVO;
    }
}
