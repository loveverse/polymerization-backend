package com.lunara.platform.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lunara.auth.converter.SystemConverter;
import com.lunara.auth.entity.SysDict;
import com.lunara.auth.mapper.SysDictMapper;
import com.lunara.auth.dto.SysDictDTO;
import com.lunara.auth.service.SysDictService;
import com.lunara.core.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author love
 * @since 2025/5/22 16:32
 */
@RequiredArgsConstructor
@Service
public class SysDictServiceImpl implements SysDictService {
    private final SysDictMapper sysDictMapper;

    private final SystemConverter systemConverter;

    @Override
    public void createDict(SysDictDTO sysDictDTO) {
        sysDictMapper.insert(systemConverter.convertDictToEntity(sysDictDTO));
    }

    @Override
    public void deleteDict(Long id) {
        sysDictMapper.deleteById(id);
    }

    @Override
    public void updateDict(SysDictDTO sysDictDTO) {
        SysDict data = sysDictMapper.selectById(sysDictDTO.getId());
        if (data == null) {
            throw new BadRequestException("不存在该字典");
        }
        sysDictMapper.updateById(systemConverter.convertDictToEntity(sysDictDTO));
    }

    @Override
    public List<SysDictDTO> getDictList() {
        List<SysDict> sysDictList = sysDictMapper.selectList(Wrappers.lambdaQuery());
        return sysDictList.stream().map(systemConverter::convertDictToDTO).collect(Collectors.toList());
    }
}
