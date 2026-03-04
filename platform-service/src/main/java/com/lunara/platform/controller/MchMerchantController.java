package com.lunara.platform.controller;

import com.github.xiaoymin.knife4j.annotations.ApiSupport;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author root
 * @since 2025/9/5 15:15
 */
@Tag(name = "商户管理")
@ApiSupport(order = 99)
@RequiredArgsConstructor
@RestController // 自动将响应转换为 json 格式
@RequestMapping("/v1/merchant")
public class MchMerchantController {
}
