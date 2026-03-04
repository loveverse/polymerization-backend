package io.choerodon.mybatis.domain;

import jakarta.persistence.criteria.JoinType;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * description
 * </p>
 *
 * @author rui.shi@hand-china.com  2019/01/2019/1/30
 */
@Getter
@Setter
public class JoinTableSql {
    private JoinType joinType;
    private String Content;

    public JoinTableSql(JoinType joinType, String content) {
        this.joinType = joinType;
        Content = content;
    }
}
