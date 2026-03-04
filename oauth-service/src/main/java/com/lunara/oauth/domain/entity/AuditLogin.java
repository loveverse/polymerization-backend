package com.lunara.oauth.domain.entity;



import io.choerodon.mybatis.annotation.ModifyAudit;
import io.choerodon.mybatis.annotation.VersionAudit;
import io.choerodon.mybatis.domain.AuditDomain;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.Date;

/**
 * 登录日志审计
 *
 * @author xingxing.wu@hand-china.com 2018-12-26 15:17:47
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(name = "登录日志审计")
@VersionAudit
@ModifyAudit
@Table(name = "hpfm_audit_login")
public class AuditLogin extends AuditDomain {

    public static final String FIELD_AUDIT_ID = "auditId";
    public static final String FIELD_AUDIT_TYPE = "auditType";
    public static final String FIELD_USER_ID = "userId";
    public static final String FIELD_LOGIN_NAME = "loginName";
    public static final String FIELD_PHONE = "phone";
    public static final String FIELD_EMAIL = "email";
    public static final String FIELD_TENANT_ID = "tenantId";
    public static final String FIELD_TENANT_NAME = "tenantName";
    public static final String FIELD_LOGIN_DATE = "loginDate";
    public static final String FIELD_LOGIN_IP = "loginIp";
    public static final String FIELD_LOGIN_CLIENT = "loginClient";
    public static final String FIELD_LOGIN_PLATFORM = "loginPlatform";
    public static final String FIELD_LOGIN_OS = "loginOs";
    public static final String FIELD_LOGIN_BROWSER = "loginBrowser";
    public static final String FIELD_LOGIN_STATUS = "loginStatus";
    public static final String FIELD_LOGIN_MESSAGE = "loginMessage";

    //
    // 业务方法(按public protected private顺序排列)
    // ------------------------------------------------------------------------------

    //
    // 数据库字段
    // ------------------------------------------------------------------------------


    @Schema(name = "表ID，主键，供其他表做外键")
    @Id
    @GeneratedValue
    private Long auditId;
    @Schema(name = "审计类型，HPFM.LOGIN_AUDIT_TYPE", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    private String auditType;
    @Schema(name = "用户ID，IAM_USER.USER_ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private Long userId;
    @Schema(name = "账号，IAM_USER.LOGIN_NAME", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    private String loginName;
    @Schema(name = "手机号，IAM_USER.SMS")
    private String phone;
    @Schema(name = "邮箱，IAM_USER.EMAIL")
    private String email;
    @Schema(name = "租户ID，IAM_USER.ORGANIZATION_ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private Long tenantId;
    @Schema(name = "登录/登出时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private Date loginDate;
    @Schema(name = "登录IP")
    private String loginIp;
    @Schema(name = "登录客户端，OAUTH_CLIENT.NAME，非显示")
    private String loginClient;
    @Schema(name = "登录平台，OAUTH_CLIENT.APPLICATION_NAME")
    private String loginPlatform;
    @Schema(name = "登录操作系统信息")
    private String loginOs;
    @Schema(name = "登录浏览器信息")
    private String loginBrowser;
    @Schema(name = "登录是否成功，1-成功，0-失败", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private Integer loginStatus;
    @Schema(name = "失败消息")
    private String loginMessage;
    @Schema(name = "用户token")
    private String accessToken;

    //
    // 非数据库字段
    // ------------------------------------------------------------------------------

    //
    // getter/setter
    // ------------------------------------------------------------------------------
}
