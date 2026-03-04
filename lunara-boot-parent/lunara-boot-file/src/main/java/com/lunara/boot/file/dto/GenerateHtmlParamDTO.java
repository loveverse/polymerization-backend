package com.lunara.boot.file.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

/**
 * 生成HTML的参数VO
 *
 * @author xianzhi.chen@hand-china.com 2019年4月29日下午4:44:35
 */
@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GenerateHtmlParamDTO {

    @Schema(name = "文档信息")
    private DocumentDTO document;
    @Schema(name = "权限信息")
    private PermissionDTO permissions;
    @Schema(name = "人员信息")
    private EditorDTO editor;
    @Schema(name = "logo信息")
    private Customization customization;
    @Schema(name = "额外字段")
    private String extra;

    public GenerateHtmlParamDTO setDocument(DocumentDTO document) {
        this.document = document;
        return this;
    }

    public GenerateHtmlParamDTO setPermissions(PermissionDTO permissions) {
        this.permissions = permissions;
        return this;
    }

    public GenerateHtmlParamDTO setEditor(EditorDTO editor) {
        this.editor = editor;
        return this;
    }

    public GenerateHtmlParamDTO setCustomization(Customization customization) {
        this.customization = customization;
        return this;
    }

    public GenerateHtmlParamDTO setExtra(String extra) {
        this.extra = extra;
        return this;
    }

    @Override
    public String toString() {
        return "GenerateHtmlParamDTO{" +
                "document=" + document +
                ", permissions=" + permissions +
                ", editor=" + editor +
                ", customization=" + customization +
                ", extra='" + extra + '\'' +
                '}';
    }
}
