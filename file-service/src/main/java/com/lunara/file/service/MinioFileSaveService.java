package com.lunara.file.service;

import com.lunara.file.dto.response.FileInfoResDto;
import com.lunara.file.entity.FileResource;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author love
 * @since 2025/4/9
 */
public interface MinioFileSaveService {
    FileInfoResDto uploadFile(MultipartFile file, String bucket);

    FileInfoResDto uploadPictureFile(MultipartFile file, String bucket);

    FileResource getFileInfo(Long id);
}
