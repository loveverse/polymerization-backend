package com.lunara.mybatis.vo;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;


@Data
public class BaseTenantVO implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long id;

    private Long tenantId;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private LocalDateTime createTime;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private LocalDateTime updateTime;

    @JsonIgnore
    private Integer deleted;

    @JsonIgnore
    private Long version;

}
