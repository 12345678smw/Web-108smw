package com.rentcar.controller.admin;

import com.rentcar.annotation.OpLog;
import com.rentcar.common.BusinessException;
import com.rentcar.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * 图片上传接口（车辆图片、轮播图）
 */
@Slf4j
@Tag(name = "17-文件上传")
@RestController
@RequestMapping("/api/admin")
public class UploadController {

    private static final List<String> ALLOWED_EXT = Arrays.asList("jpg", "jpeg", "png", "gif", "webp", "svg");

    /** 单张图片大小上限：2MB */
    private static final long MAX_IMAGE_SIZE = 2 * 1024 * 1024;

    @Value("${app.upload-dir:./uploads/}")
    private String uploadDir;

    @Operation(summary = "上传图片，返回可访问的图片地址")
    @OpLog(module = "文件管理", operation = "上传图片")
    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("上传文件不能为空");
        }
        String original = file.getOriginalFilename();
        String ext = original == null ? "" : original.substring(original.lastIndexOf('.') + 1).toLowerCase();
        if (!ALLOWED_EXT.contains(ext)) {
            throw new BusinessException("只允许上传 jpg/png/gif/webp/svg 格式的图片");
        }
        if (file.getSize() > MAX_IMAGE_SIZE) {
            throw new BusinessException("图片不能超过 2MB，请压缩后再上传");
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new BusinessException("只能上传图片文件");
        }

        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
        Path dir = Paths.get(uploadDir, datePath).toAbsolutePath().normalize();
        String fileName = UUID.randomUUID().toString().replace("-", "") + "." + ext;
        try {
            Files.createDirectories(dir);
            file.transferTo(dir.resolve(fileName).toFile());
        } catch (IOException e) {
            log.error("[图片上传失败]", e);
            throw new BusinessException("图片上传失败，请重试");
        }
        String url = "/uploads/" + datePath + "/" + fileName;
        log.info("[图片上传成功] url={}", url);
        return Result.ok("上传成功", url);
    }
}
