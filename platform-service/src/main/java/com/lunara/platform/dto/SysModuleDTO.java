package com.lunara.platform.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.lunara.core.valid.ValidGroup;
import com.lunara.mybatis.vo.BaseVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;

/**
 * @author love
 * @since 2025/5/23 15:40
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "模块信息")
@JsonIgnoreProperties(value = {"createTime", "updateTime"}, allowGetters = true)
public class SysModuleDTO extends BaseVO {
    @Null(groups = ValidGroup.Create.class)
    @NotNull(groups = ValidGroup.Update.class)
    @Schema(description = "模块id", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "1")
    private Long id;

    @NotBlank(message = "模块名称不能为空", groups = {ValidGroup.Create.class})
    @Schema(description = "模块名称")
    private String moduleName;

    @NotBlank(message = "模块key不能为空", groups = {ValidGroup.Create.class})
    @Schema(description = "模块key")
    private String moduleValue;

    @Schema(description = "模块图标")
    private String moduleIcon;

    @Schema(description = "模块配置")
    private ModuleConfig moduleConfig;

    @Schema(description = "排序值")
    private Integer sortOrder;

    @Data
    @Schema(description = "模块配置")
    public static class ModuleConfig {
        @Schema(description = "模块url")
        private String url;
    }
}

