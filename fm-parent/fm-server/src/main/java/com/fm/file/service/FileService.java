package com.fm.file.service;

import com.fm.file.vo.FileUploadVO;
import org.springframework.web.multipart.MultipartFile;

/**
 * 图片上传：统一存入 MinIO。
 */
public interface FileService {

    FileUploadVO saveImage(MultipartFile file);
}
