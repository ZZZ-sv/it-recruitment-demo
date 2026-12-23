package com.it_springboot.controller;

import com.it_springboot.vo.ResultVO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.*;

@RestController
@RequestMapping("/api/upload")
public class ImageUploadController {

    @Value("${upload.path}")
    private String uploadPath;

    @Value("${upload.url-prefix}")
    private String urlPrefix;

    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList("jpg", "jpeg", "png", "gif", "webp");
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;
    private static final List<String> ALLOWED_FILE_EXTENSIONS = Arrays.asList("pdf", "doc", "docx");
    private static final long MAX_FILE_SIZE_ATTACHMENT = 10 * 1024 * 1024;

    @PostMapping("/image")
    public ResultVO<Map<String, String>> uploadImage(HttpServletRequest request, 
                                                      @RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return ResultVO.error(400, "文件不能为空");
            }

            if (file.getSize() > MAX_FILE_SIZE) {
                return ResultVO.error(400, "文件大小不能超过5MB");
            }

            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null) {
                return ResultVO.error(400, "文件名不能为空");
            }

            String extension = getFileExtension(originalFilename);
            if (!ALLOWED_EXTENSIONS.contains(extension.toLowerCase())) {
                return ResultVO.error(400, "只支持jpg、jpeg、png、gif、webp格式的图片");
            }

            String dateFolder = new SimpleDateFormat("yyyy/MM/dd").format(new Date());
            String folderPath = uploadPath + File.separator + dateFolder;
            Path path = Paths.get(folderPath);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }

            String newFileName = UUID.randomUUID().toString() + "." + extension;
            String filePath = folderPath + File.separator + newFileName;
            File destFile = new File(filePath);
            file.transferTo(destFile);

            String fileUrl = urlPrefix + "/" + dateFolder.replace("\\", "/") + "/" + newFileName;

            Map<String, String> result = new HashMap<>();
            result.put("url", fileUrl);
            result.put("filename", newFileName);
            result.put("originalName", originalFilename);
            result.put("size", String.valueOf(file.getSize()));

            return ResultVO.success("上传成功", result);

        } catch (IOException e) {
            e.printStackTrace();
            return ResultVO.error(500, "文件上传失败：" + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "上传失败：" + e.getMessage());
        }
    }

    @PostMapping("/file")
    public ResultVO<Map<String, String>> uploadFile(HttpServletRequest request,
                                                    @RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return ResultVO.error(400, "文件不能为空");
            }

            if (file.getSize() > MAX_FILE_SIZE_ATTACHMENT) {
                return ResultVO.error(400, "文件大小不能超过10MB");
            }

            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null) {
                return ResultVO.error(400, "文件名不能为空");
            }

            String extension = getFileExtension(originalFilename);
            if (!ALLOWED_FILE_EXTENSIONS.contains(extension.toLowerCase())) {
                return ResultVO.error(400, "只支持pdf、doc、docx格式的文件");
            }

            String dateFolder = new SimpleDateFormat("yyyy/MM/dd").format(new Date());
            String folderPath = uploadPath + File.separator + "attachments" + File.separator + dateFolder;
            Path path = Paths.get(folderPath);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }

            String newFileName = UUID.randomUUID().toString() + "." + extension;
            String filePath = folderPath + File.separator + newFileName;
            File destFile = new File(filePath);
            file.transferTo(destFile);

            String fileUrl = urlPrefix + "/attachments/" + dateFolder.replace("\\", "/") + "/" + newFileName;

            Map<String, String> result = new HashMap<>();
            result.put("url", fileUrl);
            result.put("filename", newFileName);
            result.put("originalName", originalFilename);
            result.put("size", String.valueOf(file.getSize()));

            return ResultVO.success("上传成功", result);

        } catch (IOException e) {
            e.printStackTrace();
            return ResultVO.error(500, "文件上传失败：" + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "上传失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/image")
    public ResultVO<String> deleteImage(HttpServletRequest request, @RequestBody Map<String, String> requestBody) {
        try {
            String imageUrl = requestBody.get("url");
            if (imageUrl == null || imageUrl.isEmpty()) {
                return ResultVO.error(400, "图片URL不能为空");
            }

            String relativePath = imageUrl.replace(urlPrefix, "");
            if (relativePath.startsWith("/")) {
                relativePath = relativePath.substring(1);
            }

            String filePath = uploadPath + File.separator + relativePath.replace("/", File.separator);
            File file = new File(filePath);

            if (file.exists() && file.isFile()) {
                if (file.delete()) {
                    return ResultVO.success("删除成功", null);
                } else {
                    return ResultVO.error(500, "删除失败");
                }
            } else {
                return ResultVO.error(404, "文件不存在");
            }

        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "删除失败：" + e.getMessage());
        }
    }

    private String getFileExtension(String filename) {
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex > 0 && lastDotIndex < filename.length() - 1) {
            return filename.substring(lastDotIndex + 1);
        }
        return "";
    }
}
