package com.lunara.boot.platform.event.repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.choerodon.core.exception.CommonException;
import jakarta.annotation.Resource;
import org.apache.commons.collections4.CollectionUtils;
import com.lunara.boot.platform.event.Constants;
import com.lunara.boot.platform.event.vo.EventRuleVO;
import com.lunara.redis.RedisHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * 事件规则资源库模式实现，从redis缓存查找
 *
 * @author jiangzhou.bo@hand-china.com 2018/06/13 10:49
 */
public class DefaultEventRuleRepository implements EventRuleRepository {

    @Resource
    private RedisHelper redisHelper;
    @Resource
    private ObjectMapper objectMapper;

    private static final Logger logger = LoggerFactory.getLogger(DefaultEventRuleRepository.class);

    @Override
    public List<EventRuleVO> findByEventCode(String eventCode) {
        List<String> redisRules = redisHelper.lstAll(Constants.EVENT_KEY + ":" + eventCode);
        List<EventRuleVO> ruleVOList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(redisRules)) {
            redisRules.forEach(redisRule -> {
                try {
                    EventRuleVO ruleVO = objectMapper.readValue(redisRule, EventRuleVO.class);
                    ruleVOList.add(ruleVO);
                } catch (IOException e) {
                    logger.error(">>>>> 从redis读取EventRule失败");
                    throw new CommonException(e.getMessage());
                }
            });
        }
        return ruleVOList;
    }
}
