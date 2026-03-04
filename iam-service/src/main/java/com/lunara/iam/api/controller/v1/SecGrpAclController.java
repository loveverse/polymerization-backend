package com.lunara.iam.api.controller.v1;

import java.util.List;

import com.lunara.core.base.BaseController;
import com.lunara.core.util.Results;
import com.lunara.iam.api.dto.SecGrpPermissionSearchDTO;
import com.lunara.iam.app.service.SecGrpAclService;
import com.lunara.iam.config.SwaggerApiConfig;
import com.lunara.iam.domain.entity.Menu;
import com.lunara.iam.domain.entity.SecGrpAcl;
import com.lunara.iam.domain.repository.SecGrpAclRepository;
import com.lunara.starter.keyencrypt.core.Encrypt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.choerodon.core.iam.ResourceLevel;
import io.choerodon.swagger.annotation.Permission;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;

/**
 * 安全组访问权限 管理 API
 *
 * @author bojiangzhou 2020/02/12 代码优化
 * @author xingxing.wu@hand-china.com 2019-10-17 11:26:19
 */
@Api(tags = SwaggerApiConfig.SEC_GRP_ACL)
@RestController("secGrpAclController.v1")
@RequestMapping("/v1/{organizationId}/sec-grp-acls/{secGrpId}")
public class SecGrpAclController extends BaseController {

    @Autowired
    private SecGrpAclService aclService;
    @Autowired
    private SecGrpAclRepository aclRepository;

    @ApiOperation(value = "租户层-安全组权限维护-查询可添加的权限集树")
    @Permission(level = ResourceLevel.ORGANIZATION)
    @GetMapping
    public ResponseEntity<List<Menu>> listAssignableAcl(
            @PathVariable(name = "organizationId") Long tenantId,
            @ApiParam(value = "安全组ID") @PathVariable("secGrpId") @Encrypt Long secGrpId) {

        return Results.success(aclRepository.listSecGrpAssignableAcl(tenantId, secGrpId));
    }

    @ApiOperation(value = "租户层-安全组权限维护-查询已分配的权限集树")
    @Permission(level = ResourceLevel.ORGANIZATION)
    @GetMapping("/assigned")
    public ResponseEntity<List<Menu>> listAssignedAcl(
            @PathVariable(name = "organizationId") Long tenantId,
            @ApiParam(value = "安全组ID") @PathVariable("secGrpId") @Encrypt Long secGrpId,
            @Encrypt SecGrpPermissionSearchDTO queryDTO) {

        return Results.success(aclRepository.listSecGrpAssignedAcl(tenantId, secGrpId, queryDTO));
    }

    @ApiOperation(value = "租户层-安全组权限维护-新增安全组访问权限")
    @Permission(level = ResourceLevel.ORGANIZATION)
    @PostMapping
    public ResponseEntity<Void> create(
            @PathVariable(name = "organizationId") Long tenantId,
            @ApiParam(value = "安全组ID") @PathVariable("secGrpId") @Encrypt Long secGrpId,
            @RequestBody @Encrypt List<Long> permissionIds) {
        aclService.createSecGrpAcl(tenantId, secGrpId, permissionIds);
        return Results.success();
    }

    @ApiOperation(value = "租户层-安全组权限维护-删除安全组访问权限")
    @Permission(level = ResourceLevel.ORGANIZATION)
    @DeleteMapping
    public ResponseEntity<SecGrpAcl> delete(
            @PathVariable(name = "organizationId") Long tenantId,
            @ApiParam(value = "安全组ID") @PathVariable("secGrpId") @Encrypt Long secGrpId,
            @RequestBody @Encrypt List<Long> permissionIds) {
        aclService.deleteSecGrpAcl(tenantId, secGrpId, permissionIds);
        return Results.success();
    }

}
