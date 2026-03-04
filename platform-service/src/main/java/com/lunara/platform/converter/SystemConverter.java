package com.lunara.platform.converter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lunara.auth.entity.SysDict;
import com.lunara.auth.entity.SysModule;
import com.lunara.auth.entity.SysRole;
import com.lunara.auth.dto.SysDictDTO;
import com.lunara.auth.dto.SysModuleDTO;
import com.lunara.auth.dto.SysRoleDTO;
import com.lunara.auth.vo.SysRoleVO;
import com.lunara.core.exception.BadRequestException;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;


/**
 * @author love
 * @since 2025/5/24 11:27
 */
@Mapper(componentModel = "spring"/*,
        unmappedSourcePolicy = ReportingPolicy.IGNORE */// 全局忽略未映射的源字段*/
)
public interface SystemConverter {
    SystemConverter INSTANCE = Mappers.getMapper(SystemConverter.class);

    ObjectMapper objectMapper = new ObjectMapper();

    @Named("valid")
    default String valid(Integer valid) {
        return valid == null ? "NULL" : "1";
    }

    /**
     * 将ModuleConfig对象转换为JSON字符串
     */
    @Named("moduleConfigToJson")
    default String moduleConfigToJson(SysModuleDTO.ModuleConfig moduleConfig) {
        if (moduleConfig == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(moduleConfig);
        } catch (JsonProcessingException e) {
            throw new BadRequestException("模块配置转换为JSON失败", e);
        }
    }

    /**
     * 将JSON字符串转换为ModuleConfig对象
     */
    @Named("jsonToModuleConfig")
    default SysModuleDTO.ModuleConfig jsonToModuleConfig(String json) {
        if (json == null || json.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.readValue(json, SysModuleDTO.ModuleConfig.class);
        } catch (JsonProcessingException e) {
            throw new BadRequestException("JSON转换为模块配置失败", e);
        }
    }

    // SysRole 存在 valid version 等，需要手动忽略或者全局配置，不然生成的代码不会赋值
    @Mappings({
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "version", ignore = true),
            @Mapping(target = "valid", constant = "1"),
            @Mapping(target = "createTime", ignore = true),
            @Mapping(target = "updateTime", ignore = true)
    })
    SysRole convertRoleToEntity(SysRoleDTO sysRoleDTO);

    @Mappings({
            @Mapping(target = "valid", constant = "1"),
            @Mapping(target = "version", ignore = true),
    })
    SysRoleVO convertRoleToVO(SysRole sysRole);

    @Mappings({
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "version", ignore = true),
            @Mapping(target = "valid", constant = "1"),
            @Mapping(target = "createTime", ignore = true),
            @Mapping(target = "updateTime", ignore = true),
            //@Mapping(target = "moduleConfig", source = "moduleConfig", qualifiedByName = "moduleConfigToJson")
    })
    SysModule convertModuleToEntity(SysModuleDTO sysModuleDTO);

    @Mappings({
            @Mapping(target = "version", ignore = true),
            @Mapping(target = "valid", constant = "1"),
            //@Mapping(target = "moduleConfig", source = "moduleConfig", qualifiedByName = "jsonToModuleConfig")
    })
    SysModuleDTO convertModuleToDTO(SysModule sysModule);

    @Mappings({
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "version", ignore = true),
            @Mapping(target = "valid", constant = "1"),
            @Mapping(target = "createTime", ignore = true),
            @Mapping(target = "updateTime", ignore = true)
    })
    SysDict convertDictToEntity(SysDictDTO sysDictDTO);

    @Mappings({
            @Mapping(target = "valid", constant = "1"),
            @Mapping(target = "version", ignore = true)
    })
    SysDictDTO convertDictToDTO(SysDict sysDict);

}
