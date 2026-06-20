package com.levionyx.vitalis.service;

import com.levionyx.vitalis.common.BizException;
import com.levionyx.vitalis.common.ErrorCode;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;

/**
 * 本地文件存储(头像等小文件)。
 *
 * <p>布局: {@code {upload.dir}/avatars/{userId}.{ext}}
 * URL: {@code /uploads/avatars/{userId}.{ext}}
 * (WebMvcConfig 把 /uploads/** 映射到磁盘)
 */
@Slf4j
@Service
public class FileStorageService {

    private static final String AVATAR_SUBDIR = "avatars";
    private static final Set<String> ALLOWED_TYPES = Set.of(
            "image/jpeg", "image/jpg", "image/png", "image/webp"
    );

    @Value("${app.upload.dir}")
    private String uploadDir;

    private Path avatarsRoot;

    @PostConstruct
    void init() throws IOException {
        Path root = Paths.get(uploadDir, AVATAR_SUBDIR).toAbsolutePath();
        Files.createDirectories(root);
        this.avatarsRoot = root;
        log.info("FileStorageService initialized, avatars dir = {}", root);
    }

    /**
     * 保存用户头像。
     *
     * @param userId  业务用户 ID(用作文件名)
     * @param file    上传的文件
     * @return 公开 URL,前端可直接拼到 baseURL 后面
     */
    public String saveAvatar(String userId, MultipartFile file) {
        // 校验
        if (file == null || file.isEmpty()) {
            throw new BizException(ErrorCode.BAD_REQUEST, "文件为空");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_TYPES.contains(contentType.toLowerCase())) {
            throw new BizException(ErrorCode.BAD_REQUEST,
                    "不支持的图片格式,仅允许 jpg/png/webp");
        }

        // 扩展名
        String ext = switch (contentType.toLowerCase()) {
            case "image/jpeg", "image/jpg" -> ".jpg";
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            default -> ".bin";
        };

        // 路径
        Path target = avatarsRoot.resolve(userId + ext);

        // 写入
        try (InputStream in = file.getInputStream()) {
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            log.error("保存头像失败: userId={}", userId, e);
            throw new BizException(ErrorCode.INTERNAL_ERROR, "文件保存失败");
        }

        // 返回相对 URL
        return "/uploads/" + AVATAR_SUBDIR + "/" + userId + ext;
    }

    /**
     * 删除用户头像(静默失败)。
     */
    public void deleteAvatar(String userId) {
        try (var stream = Files.list(avatarsRoot)) {
            stream
                    .filter(p -> p.getFileName().toString().startsWith(userId + "."))
                    .forEach(p -> {
                        try { Files.deleteIfExists(p); }
                        catch (IOException e) { log.warn("删除头像失败: {}", p, e); }
                    });
        } catch (IOException e) {
            log.warn("列出头像目录失败", e);
        }
    }
}
