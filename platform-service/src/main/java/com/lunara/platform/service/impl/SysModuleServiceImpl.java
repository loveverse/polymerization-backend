package com.lunara.platform.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lunara.auth.converter.SystemConverter;
import com.lunara.auth.entity.SysDict;
import com.lunara.auth.entity.SysDictItem;
import com.lunara.auth.entity.SysModule;
import com.lunara.auth.mapper.SysDictItemMapper;
import com.lunara.auth.mapper.SysDictMapper;
import com.lunara.auth.mapper.SysModuleMapper;
import com.lunara.auth.dto.SysModuleDTO;
import com.lunara.auth.service.SysModuleService;
import com.lunara.core.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author love
 * @since 2025/5/23 15:38
 */
@RequiredArgsConstructor
@Service
public class SysModuleServiceImpl implements SysModuleService {
    private final SysModuleMapper sysModuleMapper;
    private final SysDictMapper sysDictMapper;
    private final SysDictItemMapper sysDictItemMapper;
    private final SystemConverter systemConverter;

    @Override
    public void createModule(SysModuleDTO sysModuleDTO) {
        sysModuleMapper.insert(systemConverter.convertModuleToEntity(sysModuleDTO));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void deleteModule(Long id) {
        sysModuleMapper.deleteById(id);
        List<SysDict> sysDictList = sysDictMapper.selectList(Wrappers.<SysDict>lambdaUpdate().eq(SysDict::getModuleId, id));
        if (!CollectionUtils.isEmpty(sysDictList)) {
            List<Long> dictIds = sysDictList.stream().map(SysDict::getId).collect(Collectors.toList());
            sysDictMapper.delete(Wrappers.<SysDict>lambdaUpdate().in(SysDict::getId, dictIds));
            sysDictItemMapper.delete(Wrappers.<SysDictItem>lambdaUpdate().in(SysDictItem::getDictId, dictIds));
        }
    }

    @Override
    public void updateModule(SysModuleDTO sysModuleDTO) {

        SysModule sysModule = sysModuleMapper.selectById(sysModuleDTO.getId());
        if (sysModule == null) {
            throw new BadRequestException("不存在该记录");
        }
        sysModuleMapper.updateById(systemConverter.convertModuleToEntity(sysModuleDTO));
    }

    @Override
    public List<SysModuleDTO> getModuleList() {
        List<SysModule> sysModules = sysModuleMapper.selectList(Wrappers.lambdaQuery());
        return sysModules.stream().map(systemConverter::convertModuleToDTO)
                .sorted(Comparator.comparing(SysModuleDTO::getSortOrder)).collect(Collectors.toList());
    }
}
