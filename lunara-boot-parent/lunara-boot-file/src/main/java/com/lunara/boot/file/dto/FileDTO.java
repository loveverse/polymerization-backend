package com.lunara.boot.file.dto;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;

/**
 * 
 * 文件DTO
 * 
 * @author xianzhi.chen@hand-china.com 2019年1月31日上午10:54:57
 */
@Setter
@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class FileDTO {

    private String fileUrl;
    private String fileType;
    private String fileName;
    private Long fileSize;
    private String bucketName;
    private Date creationDate;
    private Long createdBy;
    private String loginName;
    private String realName;

    @Override
    public String toString() {
        return "FileDTO{" +
                "fileUrl='" + fileUrl + '\'' +
                ", fileType='" + fileType + '\'' +
                ", fileName='" + fileName + '\'' +
                ", fileSize=" + fileSize +
                ", bucketName='" + bucketName + '\'' +
                ", creationDate=" + creationDate +
                ", createdBy=" + createdBy +
                ", loginName='" + loginName + '\'' +
                ", realName='" + realName + '\'' +
                '}';
    }
}
