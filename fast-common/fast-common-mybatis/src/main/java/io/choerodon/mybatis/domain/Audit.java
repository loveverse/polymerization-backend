package io.choerodon.mybatis.domain;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * Created by xausky on 3/20/17.
 */
@Setter
@Getter
public class Audit {
    private Date now;
    private Long user;

}
