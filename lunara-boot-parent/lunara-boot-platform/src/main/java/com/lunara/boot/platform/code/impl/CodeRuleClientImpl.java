package com.lunara.boot.platform.code.impl;

import com.lunara.boot.platform.code.CodeRuleClient;
import com.lunara.boot.platform.code.entity.CodeRule;
import com.lunara.boot.platform.code.entity.CodeRuleDetail;
import com.lunara.boot.platform.code.entity.CodeRuleDist;
import com.lunara.boot.platform.code.feign.CodeRuleRemoteService;
import com.lunara.core.util.ResponseUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collections;

/**
 * <p>
 * 编码规则客户端实现
 * </p>
 *
 * @author qingsheng.chen 2019/3/5 星期二 14:45
 */
@Component
@RequiredArgsConstructor
public class CodeRuleClientImpl implements CodeRuleClient {
    private final CodeRuleRemoteService codeRuleRemoteService;

    @Override
    public CodeRule getCodeRule(long tenantId, long codeRuleId) {
        return ResponseUtils.getResponse(codeRuleRemoteService.getCodeRule(tenantId, codeRuleId), CodeRule.class);
    }

    @Override
    public CodeRule getCodeRule(long tenantId, String ruleCode) {
        return ResponseUtils.getResponse(codeRuleRemoteService.getCodeRule(tenantId, ruleCode), CodeRule.class);
    }

    @Override
    public CodeRule saveCodeRule(long tenantId, CodeRule codeRule) {
        return ResponseUtils.getResponse(codeRuleRemoteService.saveCodeRule(tenantId, codeRule), CodeRule.class);
    }

    @Override
    public CodeRuleDist saveCodeRuleDist(long tenantId, CodeRuleDist codeRuleDist) {
        return ResponseUtils.getResponse(codeRuleRemoteService.saveCodeRuleDist(tenantId, codeRuleDist), CodeRuleDist.class);
    }

    @Override
    public CodeRuleDetail saveCodeRuleDetail(long tenantId, CodeRuleDetail codeRuleDetail) {
        return ResponseUtils.getResponse(codeRuleRemoteService.saveCodeRuleDetail(tenantId, codeRuleDetail), CodeRuleDetail.class);
    }

    @Override
    public void deleteCodeRule(long tenantId, CodeRule codeRule) {
        ResponseUtils.getResponse(codeRuleRemoteService.deleteCodeRule(tenantId, Collections.singletonList(codeRule)), Void.class);
    }

    @Override
    public void deleteCodeRuleDist(long tenantId, CodeRuleDist codeRuleDist) {
        ResponseUtils.getResponse(codeRuleRemoteService.deleteCodeRuleDist(tenantId, Collections.singletonList(codeRuleDist)), Void.class);
    }

    @Override
    public void deleteCodeRuleDetail(long tenantId, CodeRuleDetail codeRuleDetail) {
        ResponseUtils.getResponse(codeRuleRemoteService.deleteCodeRuleDetail(tenantId, Collections.singletonList(codeRuleDetail)), Void.class);
    }
}
