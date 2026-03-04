package com.lunara.platform.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.gitee.sunchenbin.mybatis.actable.annotation.Column;
import com.gitee.sunchenbin.mybatis.actable.annotation.Table;
import com.lunara.mybatis.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * @author root
 * @since 2025/9/5 14:59
 */

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("mch_merchant")
@Table(value = "mch_merchant", comment = "商户表")
public class MchMerchant extends BaseEntity {
    @TableId(type = IdType.AUTO)
    @Column(comment = "id", isAutoIncrement = true, isKey = true)
    private Long id;

    @Column(comment = "商户编号", length = 100, isNull = false)
    private String merchantNo;

    @Column(comment = "商户名称", isNull = false)
    private String merchantName;

    @Column(comment = "商户logo")
    private String logoUrl;

    @Column(comment = "联系人", length = 100, isNull = false)
    private String contactPerson;

    @Column(comment = "手机号（初始账号）", length = 100, isNull = false)
    private String contactPhone;

    @Column(comment = "邮箱")
    private String contactEmail;

    @Column(comment = "省份")
    private String province;

    @Column(comment = "城市")
    private String city;

    @Column(comment = "县/区")
    private String district;

    @Column(comment = "详细地址")
    private String address;


    @Column(comment = "商户状态：0-禁用，1-正常", length = 1, isNull = false, defaultValue = "1")
    private Integer status;
}
