package com.lunara.core.config;

import com.lunara.core.analysis.Slf4jFailureAnalysisReporter;
import com.lunara.core.analysis.StartedFailureAnalyzer;
import org.springframework.boot.diagnostics.FailureAnalysisReporter;
import org.springframework.boot.diagnostics.FailureAnalyzer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author root
 * @since 2026/3/2 17:30
 */
@Configuration
public class CustomFailureConfig {
    @Bean
    public FailureAnalyzer startedFailureAnalyzer() {
        return new StartedFailureAnalyzer();
    }

    @Bean
    public FailureAnalysisReporter slf4jFailureAnalysisReporter() {
        return new Slf4jFailureAnalysisReporter();
    }
}
