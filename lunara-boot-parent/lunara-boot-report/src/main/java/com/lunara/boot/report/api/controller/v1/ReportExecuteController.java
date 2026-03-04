package com.lunara.boot.report.api.controller.v1;

import javax.servlet.http.HttpServletRequest;

import com.lunara.boot.report.app.ReportExecuteService;
import com.lunara.boot.report.configure.ReportClientApiConfig;
import com.lunara.core.util.Results;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.choerodon.swagger.annotation.Permission;


/**
 * 异步报表请求
 *
 * @author shuangfei.zhu@hand-china.com 2020/06/23 14:10
 */
@Tag(name = ReportClientApiConfig.REPORT_EXECUTE)
@RestController("reportExecuteController.v1")
@RequestMapping("/v1")
@RequiredArgsConstructor
public class ReportExecuteController {

    private final ReportExecuteService reportExecuteService;


    @Operation(summary = "报表执行")
    @Permission(permissionLogin = true)
    @GetMapping("/report/execute")
    public ResponseEntity<String> execute(HttpServletRequest request) {
        return Results.success(reportExecuteService.execute(request));
    }
}
