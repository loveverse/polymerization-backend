package com.lunara.mybatis.controller;


import com.lunara.core.util.Results;
import com.lunara.mybatis.domian.MultiLanguage;
import com.lunara.mybatis.service.MultiLanguageService;
import io.choerodon.core.base.BaseController;
import io.choerodon.swagger.annotation.Permission;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 多语言查询API
 * </p>
 *
 * @author qingsheng.chen 2018/9/16 星期日 14:41
 */
@Tag(name = "多语言查询API")
@Hidden
@RequiredArgsConstructor
@RestController("mybatis.multiLanguageController.v1")
@RequestMapping("/v1/hidden/multi-language")
public class MultiLanguageController extends BaseController {

    private final MultiLanguageService multiLanguageService;


    @Operation(summary = "多语言字段查询")
    @PostMapping
    @Permission(permissionLogin = true)
    public ResponseEntity<List<MultiLanguage>> listMultiLanguageHidden(@RequestParam String className,
                                                                       @RequestParam String fieldName,
                                                                       @RequestBody Map<String, Object> pkValue) {
        Assert.isTrue(!CollectionUtils.isEmpty(pkValue), "pk Value must be not empty!");
        return Results.success(multiLanguageService.listMultiLanguage(className, fieldName, pkValue));
    }
}
