package com.lunara.boot.scheduler.app.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.choerodon.core.exception.CommonException;
import com.lunara.boot.scheduler.api.dto.JobLogDTO;
import com.lunara.boot.scheduler.app.service.JobLogBackService;
import com.lunara.boot.scheduler.infra.constant.BootSchedulerConstant;
import com.lunara.boot.scheduler.infra.feign.SchedulerFeignClient;
import com.lunara.core.base.BaseConstants;
import com.lunara.redis.RedisQueueHelper;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

/**
 * 日志应用服务实现
 *
 * @author shuangfei.zhu@hand-china.com 2019/01/24 10:10
 */
@Service
@RequiredArgsConstructor
public class JobLogBackServiceImpl implements JobLogBackService {

    private final ObjectMapper objectMapper;
    private final RedisQueueHelper queueHelper;
    private final SchedulerFeignClient feignClient;



    @Override
    public void updateLog(JobLogDTO jobLogDTO) {
        // 直接请求服务端回写日志，若回写失败，使用redis消息队列
        ResponseEntity<String> response = feignClient.callback(BaseConstants.DEFAULT_TENANT_ID, jobLogDTO);
        String result = response.getBody();
        if (!BootSchedulerConstant.Response.SUCCESS.equals(result)) {
            try {
                queueHelper.push(BootSchedulerConstant.QUEUE_NAME, objectMapper.writeValueAsString(jobLogDTO));
            } catch (JsonProcessingException e) {
                throw new CommonException(e);
            }
        }
    }
}
