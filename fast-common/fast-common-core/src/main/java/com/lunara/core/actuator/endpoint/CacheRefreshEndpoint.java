package com.lunara.core.actuator.endpoint;

import com.lunara.core.actuator.cache.CacheRefresher;
import com.lunara.core.util.AsyncTask;
import com.lunara.core.util.CommonExecutor;
import com.lunara.core.util.Results;
import io.choerodon.swagger.annotation.Permission;
import io.swagger.v3.oas.annotations.Hidden;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 缓存刷新端点
 *
 * @author bojiangzhou
 */
@Controller
@Hidden
public class CacheRefreshEndpoint {

    public static final String REFRESH_CACHE_ENDPOINT = "/v2/actuator/cache-refresh";

    private final List<AsyncTask<Boolean>> taskList;

    public CacheRefreshEndpoint(Optional<List<CacheRefresher>> cacheRefreshers) {
        List<CacheRefresher> refresherList = cacheRefreshers.orElse(new ArrayList<>());
        this.taskList = refresherList.stream().map(item -> new AsyncTask<Boolean>() {
            @Override
            public String taskName() {
                return item.getClass().getName();
            }

            @Override
            public Boolean doExecute() {
                item.refreshCache();
                return true;
            }
        }).collect(Collectors.toUnmodifiableList());
    }

    @ResponseBody
    @GetMapping(REFRESH_CACHE_ENDPOINT)
    @Permission(permissionWithin = true)
    public ResponseEntity<Void> refreshServiceCache() {
        if (CollectionUtils.isNotEmpty(taskList)) {
            CommonExecutor.batchExecuteAsync(taskList, "RefreshCache");
        }
        return Results.success();
    }
}
