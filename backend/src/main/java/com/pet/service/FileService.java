package com.pet.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

/**
 * 文件上传业务逻辑层
 *
 * <p>提供文件上传相关的业务操作，包括：</p>
 * <ul>
 *   <li>文件上传到服务器本地磁盘</li>
 *   <li>自动创建上传目录</li>
 *   <li>使用UUID生成唯一文件名，避免文件名冲突</li>
 * </ul>
 *
 * @author pet
 */
@Service
public class FileService {

    /** 文件上传路径，从配置文件读取 */
    @Value("${file.upload.path}")
    private String uploadPath;

    /**
     * 上传文件
     * 将上传的文件保存到服务器本地磁盘，使用UUID重命名文件以避免冲突
     *
     * @param file 上传的文件（MultipartFile）
     * @return 文件访问的相对URL路径，如 /uploads/xxxxxxxx.jpg
     * @throws IOException 文件保存失败时抛出异常
     */
    public String upload(MultipartFile file) throws IOException {
        // 如果上传目录不存在则创建
        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        // 获取原始文件名，提取文件扩展名
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }

        // 使用UUID生成唯一文件名
        String newFilename = UUID.randomUUID().toString().replace("-", "") + extension;

        // 保存文件到磁盘
        File destFile = new File(uploadPath + File.separator + newFilename);
        file.transferTo(destFile);

        // 返回文件访问的相对URL路径
        return "/uploads/" + newFilename;
    }
}
