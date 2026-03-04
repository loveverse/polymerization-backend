package com.lunara.boot.file.properties;

import lombok.Data;
import lombok.Getter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * OnlyOffice配置属性类
 *
 * @author xianzhi.chen@hand-china.com 2019年4月29日下午3:09:46
 */
@Data
@ConfigurationProperties(prefix = OnlyOfficeConfigProperties.PREFIX)
public class OnlyOfficeConfigProperties {

    /**
     * 配置前缀
     */
    static final String PREFIX = "lunara.file.only-office";

    /**
     * 在线编辑器
     */
    private String editType = "hoffice";
    /**
     * 文件key缓存过期时间（天）
     */
    private Long fileKeyExpire = 30L;
    /**
     * document Sever token
     */
    private String token;
    /**
     * document Sever 路径
     */
    private String docServerUrl;
    /**
     * 回调地址所在服务路径
     */
    private String callBackUrl;
    /**
     * 生成预览文件接口
     */
    private String converterUrl;
    /**
     * hoffice的logo
     */
    private String logoImage = "";
    /**
     * hoffice的logo链接
     */
    private String logoLink = "";
    /**
     * hoffice的加载logo
     */
    private String preloaderLogoImage = "";
}
