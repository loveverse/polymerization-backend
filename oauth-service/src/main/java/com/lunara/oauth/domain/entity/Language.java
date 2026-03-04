package com.lunara.oauth.domain.entity;

import io.choerodon.mybatis.annotation.MultiLanguage;
import io.choerodon.mybatis.annotation.MultiLanguageField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.persistence.Id;
import javax.persistence.Table;

/**
 * @author qingsheng.chen@hand-china.com
 */
@Data
@Schema(name = "系统语言")
@MultiLanguage
@Table(name = "fd_language")
public class Language {
    @Id
    private Long id;
    private String code;
    private String name;
    @MultiLanguageField
    private String description;

}
