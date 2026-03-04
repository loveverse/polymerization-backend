package com.lunara.core.analysis;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.diagnostics.FailureAnalysis;
import org.springframework.boot.diagnostics.FailureAnalysisReporter;
import org.springframework.util.StringUtils;

/**
 * 用于Slf4j日志打印的失败分析报告器
 *
 * @author XCXCXCXCX
 * @date 2020/6/11 1:16 下午
 */
@Slf4j
public class Slf4jFailureAnalysisReporter implements FailureAnalysisReporter {


    @Override
    public void report(FailureAnalysis failureAnalysis) {
        if (log.isDebugEnabled()) {
            log.debug("Application failed to start due to an exception",
                    failureAnalysis.getCause());
        }
        if (log.isErrorEnabled()) {
            log.error(buildMessage(failureAnalysis));
        }
    }

    private String buildMessage(FailureAnalysis failureAnalysis) {
        StringBuilder builder = new StringBuilder();
        builder.append(String.format("%n%n"));
        builder.append(String.format("***************************%n"));
        builder.append(String.format("APPLICATION FAILED TO START%n"));
        builder.append(String.format("***************************%n%n"));
        builder.append(String.format("Description:%n%n"));
        builder.append(String.format("%s%n", failureAnalysis.getDescription()));
        if (StringUtils.hasText(failureAnalysis.getAction())) {
            builder.append(String.format("%nAction:%n%n"));
            builder.append(String.format("%s%n", failureAnalysis.getAction()));
        }
        return builder.toString();
    }

}
