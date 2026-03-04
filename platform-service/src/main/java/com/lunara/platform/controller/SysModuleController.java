package com.lunara.platform.controller;

import com.lunara.auth.dto.SysModuleDTO;
import com.lunara.auth.service.SysModuleService;
import com.lunara.core.http.ResponseCode;
import com.lunara.core.http.ResponseData;
import com.lunara.core.valid.ValidGroup;
import com.lunara.security.annotation.HasPermission;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author love
 * @since 2025/5/23 15:39
 */
@Tag(name = "模块管理")
@RequiredArgsConstructor
@RestController
@RequestMapping("/v1/system/module")
public class SysModuleController {
    private final SysModuleService sysModuleService;

    @Operation(summary = "新增模块")
    //@HasPermission("sys:module:add")
    @PostMapping("/create")
    public ResponseData<Void> createModule(@Validated(ValidGroup.Create.class) @RequestBody SysModuleDTO sysModuleDTO) {
        sysModuleService.createModule(sysModuleDTO);
        return ResponseCode.SUCCESS.getResponse("添加成功");
    }

    @Operation(summary = "删除模块")
    @HasPermission("sys:module:delete")
    @DeleteMapping("/delete")
    public ResponseData<Void> deleteModules(@RequestParam("id") Long id) {
        sysModuleService.deleteModule(id);
        return ResponseCode.SUCCESS.getResponse("删除成功");
    }

    @Operation(summary = "更新模块")
    @HasPermission("sys:module:update")
    @PutMapping("/update")
    public ResponseData<Void> updateModule(@Validated(ValidGroup.Update.class) @RequestBody SysModuleDTO sysModuleReqDTO) {
        sysModuleService.updateModule(sysModuleReqDTO);
        return ResponseCode.SUCCESS.getResponse("编辑成功");
    }

    @Operation(summary = "模块列表")
    @GetMapping("/list")
    public ResponseData<List<SysModuleDTO>> getModuleList() {
        List<SysModuleDTO> moduleList = sysModuleService.getModuleList();
        return ResponseCode.SUCCESS.getResponse(moduleList);
    }
}
