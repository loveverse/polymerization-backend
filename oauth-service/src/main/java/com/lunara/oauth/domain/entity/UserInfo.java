package com.lunara.oauth.domain.entity;

import io.choerodon.mybatis.annotation.ModifyAudit;
import io.choerodon.mybatis.annotation.VersionAudit;
import io.choerodon.mybatis.domain.AuditDomain;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Id;
import javax.persistence.Table;
import java.time.LocalDate;

/**
 *
 * @author bojiangzhou 2018/06/30
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ModifyAudit
@VersionAudit
@Table(name = "hiam_user_info")
public class UserInfo extends AuditDomain {



    //
    // getter/setter
    // ------------------------------------------------------------------------------
    @Id
    private Long userId;
    /**
     * -- GETTER --
     *
     * @return 企业名称
     */
    private String companyName;
    /**
     * -- GETTER --
     *
     * @return 邀请码
     */
    private String invitationCode;
    /**
     * -- GETTER --
     *
     * @return 员工id
     */
    private Long employeeId;
    /**
     * -- GETTER --
     *
     * @return 协议id
     */
    private Long textId;
    /**
     * -- GETTER --
     *
     * @return 密码安全等级，值集：HIAM.SECURITY_LEVEL
     */
    private String securityLevelCode;
    /**
     * -- GETTER --
     *
     * @return 有效日期从
     */
    private LocalDate startDateActive;
    /**
     * -- GETTER --
     *
     * @return 有效日期至
     */
    private LocalDate endDateActive;
    /**
     * -- GETTER --
     *
     * @return 电话是否已验证
     */
    private Integer phoneCheckFlag;
    /**
     * -- GETTER --
     *
     * @return 邮箱是否已验证
     */
    private Integer emailCheckFlag;
    /**
     * -- GETTER --
     *
     * @return 账户锁定日期
     */
    private LocalDate lockedDate;
    /**
     * -- GETTER --
     *
     * @return 日期格式
     */
    private String dateFormat;
    /**
     * -- GETTER --
     *
     * @return 时间格式
     */
    private String timeFormat;


}
