package com.lunara.oauth.domain.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.lunara.oauth.domain.vo.Role;
import com.lunara.oauth.security.constant.LoginField;
import io.choerodon.mybatis.annotation.ModifyAudit;
import io.choerodon.mybatis.annotation.VersionAudit;
import io.choerodon.mybatis.domain.AuditDomain;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
@ModifyAudit
@VersionAudit
@Table(name = "iam_user")
public class User extends AuditDomain implements Serializable {
    @Serial
    private static final long serialVersionUID = 1280333995775842225L;

    public static final String FIELD_PASSWORD = "password";
    public static final String FIELD_LOCKED = "locked";
    public static final String FIELD_LOCKED_DATE = "locked_date";
    public static final String FIELD_LOCKED_UNTIL_AT = "lockedUntilAt";
    public static final String FIELD_LAST_PASSWORD_UPDATED_AT = "lastPasswordUpdatedAt";
    public static final String FIELD_ENABLE_SECONDARY_CHECK = "enableSecondaryCheck";
    public static final String FIELD_PHONE = "phone";

    /**
     * 线程安全的，放心用
     */
    private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder();

    /**
     * 加密密码的同时，检测密码安全度
     */
    public void encodePassword() {
        this.password = ENCODER.encode(this.getPassword());
    }

    public void unlocked() {
        this.locked = false;
        this.lockedDate = null;
        this.lockedUntilAt = null;
    }

    @Id
    @GeneratedValue
    private Long id;

    private String loginName;

    private String email;

    private Long organizationId;

    @Column(name = "hash_password")
    private String password;

    private String realName;

    private String phone;

    private String internationalTelCode;

    private String imageUrl;

    private String profilePhoto;

    private String language;

    private String timeZone;

    private Date lastPasswordUpdatedAt;

    private Date lastLoginAt;

    @Column(name = "is_enabled")
    private Boolean enabled;

    @Column(name = "is_locked")
    private Boolean locked;

    @Column(name = "is_ldap")
    private Boolean ldap;

    private Date lockedUntilAt;

    private Integer passwordAttempt;

    @Column(name = "is_admin")
    private Boolean admin;

    private String userType;

    // ===============================================================================
    // 以下字段为UserInfo的字段，User与UserInfo是一对一关系
    // ===============================================================================

    @Transient
    private Date lockedDate;
    @Transient
    private Long employeeId;
    @Transient
    private LocalDate startDateActive;
    @Transient
    private LocalDate endDateActive;
    @Transient
    private Integer phoneCheckFlag;
    @Transient
    private Integer emailCheckFlag;
    @Transient
    private Long defaultCompanyId;
    @Transient
    private LocalDate birthday;
    @Transient
    private String nickname;
    @Transient
    private Integer gender;
    @Transient
    private Long countryId;
    @Transient
    private Long regionId;
    @Transient
    private Integer passwordResetFlag;
    @Transient
    private Boolean secCheckPhoneFlag;
    @Transient
    private Boolean secCheckEmailFlag;

    @Transient
    @JsonIgnore
    private transient List<Role> roles;

    //
    // 额外查询字段
    // ------------------------------------------------------------------------------

    @Transient
    @JsonIgnore
    private Long tenantId;
    @Transient
    private String tenantName;
    @Transient
    @JsonIgnore
    private Integer tenantEnabledFlag;
    /**
     * 使用哪个字段登录的
     */
    @Transient
    @JsonIgnore
    private transient LoginField loginField;


    public User() {

    }

    public User(Long id) {
        this.id = id;
    }

    public User(Long id, Long organizationId) {
        this.id = id;
        this.organizationId = organizationId;
    }

    /**
     * 判断当前用户是否开启了二次校验
     *
     * @return true 开启了二次校验 false 未开启二次校验
     */
    public boolean isOpenSecCheck() {
        // 只要二次校验手机标识和二次校验邮箱校验开启了一个，就认为开启了二次校验
        return BooleanUtils.isTrue(this.secCheckPhoneFlag) || BooleanUtils.isTrue(this.secCheckEmailFlag);
    }
}
