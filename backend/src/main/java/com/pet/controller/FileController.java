package com.pet.controller;

import com.pet.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

/**
 * 文件上传控制器
 *
 * <p>提供文件上传接口，上传后返回可访问的文件URL。</p>
 * <ul>
 *   <li>支持图片等文件上传</li>
 *   <li>使用 UUID 重命名文件，避免文件名冲突</li>
 *   <li>文件保存到本地磁盘，通过静态资源映射对外提供访问</li>
 * </ul>
 *
 * @author pet
 */
@RestController
@RequestMapping("/api/file")
public class FileController {

    /** 文件上传保存路径，从配置文件读取 */
    @Value("${file.upload.path}")
    private String uploadPath;

    /**
     * 上传文件
     * 将文件保存到本地磁盘，使用 UUID 重命名，返回文件访问URL
     *
     * @param file 上传的文件
     * @return 文件访问URL（如：/uploads/xxxxxxxx.jpg）
     */
    @PostMapping("/upload")
    public Result upload(@RequestParam MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("上传文件不能为空");
        }
        // 获取原始文件名及扩展名
        String originalFilename = file.getOriginalFilename();
        String suffix = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        // 使用 UUID 生成新文件名，避免重名
        String newFilename = UUID.randomUUID().toString().replace("-", "") + suffix;
        // 确保上传目录存在
        File dir = new File(uploadPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        // 保存文件到本地磁盘
        try {
            file.transferTo(new File(uploadPath + newFilename));
        } catch (IOException e) {
            return Result.error("文件上传失败：" + e.getMessage());
        }
        // 返回可访问的文件URL
        String url = "/uploads/" + newFilename;
        return Result.success(url);
    }
}
