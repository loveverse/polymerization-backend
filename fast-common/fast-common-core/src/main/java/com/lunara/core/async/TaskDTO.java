package com.lunara.core.async;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 异步任务DTO
 * @author XCXCXCXCX
 * @date 2019/8/7
 */
@Data
public class TaskDTO {
    private Long taskId;
    private String taskCode;
    private String taskName;
    private String hostName;
    private String serviceName;
    private Long tenantId;
    private Long userId;
    private AsyncTaskState state;
    private String errorInfo;
    private String downloadUrl;
    private Date endDateTime;
}
