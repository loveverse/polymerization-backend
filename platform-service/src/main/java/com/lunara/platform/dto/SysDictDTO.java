package com.lunara.platform.dto;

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
 * @since 2025/5/22 16:34
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "字典信息")
public class SysDictDTO extends BaseVO {

    @Null(groups = ValidGroup.Create.class)
    @NotNull(groups = ValidGroup.Update.class)
    @Schema(description = "字典id", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "1")
    private Long id;

    @NotBlank(message = "字典名（英文）不能为空", groups = {ValidGroup.Create.class})
    @Schema(description = "字典名（英文）", maxLength = 100, example = "gender_type")
    private String dictValue;

    @NotBlank(message = "字典名（中文）不能为空", groups = {ValidGroup.Create.class})
    @Schema(description = "字典名（中文名）", maxLength = 100, example = "性别")
    private String dictLabel;

    @Schema(description = "业务模块分组,null为通用", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private Long moduleId;

}
