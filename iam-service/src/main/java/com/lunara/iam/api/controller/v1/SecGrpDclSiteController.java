package com.lunara.iam.api.controller.v1;

import java.util.List;

import com.lunara.core.base.BaseController;
import com.lunara.core.util.Results;
import com.lunara.iam.api.dto.SecGrpDclDTO;
import com.lunara.iam.api.dto.SecGrpDclQueryDTO;
import com.lunara.iam.app.service.SecGrpDclService;
import com.lunara.iam.config.SwaggerApiConfig;
import com.lunara.iam.domain.entity.SecGrpDclLine;
import com.lunara.starter.keyencrypt.core.Encrypt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.choerodon.core.iam.ResourceLevel;
import io.choerodon.mybatis.pagehelper.domain.PageRequest;
import io.choerodon.swagger.annotation.Permission;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import springfox.documentation.annotations.ApiIgnore;

/**
 * 安全组数据权限 管理 API
 *
 * @author xingxing.wu@hand-china.com 2019-10-20 10:20:22
 */
@Api(tags = SwaggerApiConfig.SEC_GRP_DCL_SITE)
@RestController("secGrpDclSiteController.v1")
@RequestMapping("/v1/sec-grp-dcls/{secGrpId}")
public class SecGrpDclSiteController extends BaseController {

    @Autowired
    private SecGrpDclService secGrpDclService;

    @ApiOperation("安全组数据权限——我的安全组查询数据权限")
    @Permission(level = ResourceLevel.SITE)
    @GetMapping("/authority")
    public ResponseEntity<SecGrpDclDTO> querySecGrpDclAuthority(
            @ApiParam(value = "安全组ID") @PathVariable @Encrypt Long secGrpId,
            @Encrypt SecGrpDclQueryDTO queryDTO,
            @ApiIgnore PageRequest pageRequest) {
        return Results.success(secGrpDclService.querySecGrpDclAuthority(secGrpId, queryDTO, pageRequest));
    }

    @ApiOperation("安全组数据权限——我的安全组查询可以添加的数据权限")
    @Permission(level = ResourceLevel.SITE)
    @GetMapping("/authority/assignable")
    public ResponseEntity<SecGrpDclDTO> querySecGrpDclAssignableAuthority(
            @ApiParam(value = "安全组ID") @PathVariable @Encrypt Long secGrpId,
            @Encrypt SecGrpDclQueryDTO queryDTO,
            @ApiIgnore PageRequest pageRequest) {
        return Results.success(secGrpDclService.querySecGrpDclAssignableAuthority(secGrpId, queryDTO, pageRequest));
    }

    @ApiOperation("安全组数据权限-上级安全组或子安全组查询已添加的数据权限")
    @Permission(level = ResourceLevel.SITE)
    @GetMapping("/authority/assigned")
    public ResponseEntity<SecGrpDclDTO> querySecGrpDclAssignedAuthority(
            @ApiParam(value = "安全组ID") @PathVariable @Encrypt Long secGrpId,
            @Encrypt SecGrpDclQueryDTO queryDTO,
            @ApiIgnore PageRequest pageRequest) {
            return Results.success(secGrpDclService.querySecGrpDclAssignedAuthority(secGrpId, queryDTO, pageRequest));
    }

    @ApiOperation("安全组数据权限-新增安全组数据权限")
    @Permission(level = ResourceLevel.SITE)
    @PostMapping("/authority")
    public ResponseEntity<Void> saveSecGrpDclAuthority(
            @ApiParam(value = "安全组ID") @PathVariable @Encrypt Long secGrpId,
            @ApiParam(value = "权限类型编码") @RequestParam String authorityTypeCode,
            @ApiParam(value = "安全组数据权限行列表") @RequestBody @Encrypt List<SecGrpDclLine> dclLines) {

        secGrpDclService.saveSecGrpDclAuthority(secGrpId, authorityTypeCode, dclLines);
        return Results.success();
    }

    @ApiOperation("安全组数据权限-删除安全组数据权限")
    @Permission(level = ResourceLevel.SITE)
    @DeleteMapping("/authority")
    public ResponseEntity<Void> deleteSecGrpDclAuthority(
            @ApiParam(value = "安全组ID") @PathVariable @Encrypt Long secGrpId,
            @ApiParam(value = "权限类型编码") @RequestParam String authorityTypeCode,
            @ApiParam(value = "安全组数据权限行列表") @RequestBody @Encrypt List<SecGrpDclLine> dclLines) {

        secGrpDclService.deleteSecGrpDclAuthority(secGrpId, authorityTypeCode, dclLines);
        return Results.success();
    }

}
