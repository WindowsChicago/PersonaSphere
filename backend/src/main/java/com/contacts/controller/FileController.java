package com.contacts.controller;

import com.contacts.util.DBUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

/**
 * 文件控制器
 * 处理头像图片上传
 */
@RestController
@RequestMapping("/api/file")
public class FileController {

    private static final Logger LOGGER = LoggerFactory.getLogger(FileController.class);

    @Autowired
    private DBUtil dbUtil;

    @Value("${file.upload.path:./uploads/}")
    private String uploadPath;

    /**
     * 上传联系人头像
     */
    @PostMapping("/uploadContactPic")
    public ApiResponse uploadContactPic(
            @RequestParam("file") MultipartFile file,
            @RequestParam("ctId") String ctId) {

        if (ctId == null || ctId.trim().isEmpty()) {
            return ApiResponse.error("联系人ID不能为空");
        }
        if (file == null || file.isEmpty()) {
            return ApiResponse.error("请选择要上传的文件");
        }

        try {
            // 确保上传目录存在
            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String suffix = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String savedName = ctId.trim() + suffix;
            Path filePath = Paths.get(uploadPath, savedName);
            Files.write(filePath, file.getBytes());

            // 获取最大图片ID
            int maxPicId = dbUtil.getMaxContactPicID();
            String picId = "CP" + String.format("%03d", maxPicId + 1);

            // 更新数据库中的图片记录
            boolean dbSuccess = dbUtil.updateContactPic(ctId.trim(), picId, savedName);
            if (!dbSuccess) {
                LOGGER.error("更新数据库图片记录失败, ctId: {}", ctId);
                return ApiResponse.error("头像保存失败，请重试");
            }

            Map<String, String> result = new HashMap<>();
            result.put("picId", picId);
            result.put("picName", savedName);
            LOGGER.info("上传联系人头像成功, ctId: {}, picName: {}", ctId, savedName);
            return ApiResponse.success("上传成功", result);
        } catch (IOException e) {
            LOGGER.error("文件上传失败", e);
            return ApiResponse.error("文件上传失败: " + e.getMessage());
        }
    }

    /**
     * 上传用户头像
     */
    @PostMapping("/uploadUserPic")
    public ApiResponse uploadUserPic(
            @RequestParam("file") MultipartFile file,
            @RequestParam("userId") String userId) {

        if (userId == null || userId.trim().isEmpty()) {
            return ApiResponse.error("用户ID不能为空");
        }
        if (file == null || file.isEmpty()) {
            return ApiResponse.error("请选择要上传的文件");
        }

        try {
            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            String originalFilename = file.getOriginalFilename();
            String suffix = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String savedName = "user_" + userId.trim() + suffix;
            Path filePath = Paths.get(uploadPath, savedName);
            Files.write(filePath, file.getBytes());

            boolean dbSuccess = dbUtil.updateUserPic(userId.trim(), savedName);
            if (!dbSuccess) {
                LOGGER.error("更新用户头像DB失败, userId: {}", userId);
                return ApiResponse.error("头像保存失败，请重试");
            }

            Map<String, String> result = new HashMap<>();
            result.put("picName", savedName);
            LOGGER.info("上传用户头像成功, userId: {}, picName: {}", userId, savedName);
            return ApiResponse.success("上传成功", result);
        } catch (IOException e) {
            LOGGER.error("文件上传失败", e);
            return ApiResponse.error("文件上传失败: " + e.getMessage());
        }
    }
}
