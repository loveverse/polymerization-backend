package com.lunara.boot.file.dto;

import lombok.Getter;

/**
 * description
 *
 * @author shuangfei.zhu@hand-china.com 2019/07/19 16:42
 */
@Getter
public class ConverterParamDTO {

    /**
     * 是否异步
     */
    private Boolean async;
    /**
     * 文件原类型
     */
    private String filetype;
    /**
     * 文件的唯一标识
     */
    private String key;
    /**
     * 生成的文件类型
     */
    private String outputtype;
    /**
     * 文件名
     */
    private String title;
    /**
     * 可访问文件的路径
     */
    private String url;

    public ConverterParamDTO setAsync(Boolean async) {
        this.async = async;
        return this;
    }

    public ConverterParamDTO setFiletype(String filetype) {
        this.filetype = filetype;
        return this;
    }

    public ConverterParamDTO setKey(String key) {
        this.key = key;
        return this;
    }

    public ConverterParamDTO setOutputtype(String outputtype) {
        this.outputtype = outputtype;
        return this;
    }

    public ConverterParamDTO setTitle(String title) {
        this.title = title;
        return this;
    }

    public ConverterParamDTO setUrl(String url) {
        this.url = url;
        return this;
    }

    @Override
    public String toString() {
        return "ConverterDTO{" +
                "async=" + async +
                ", filetype='" + filetype + '\'' +
                ", key='" + key + '\'' +
                ", outputtype='" + outputtype + '\'' +
                ", title='" + title + '\'' +
                ", url='" + url + '\'' +
                '}';
    }
}
