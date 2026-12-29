package com.ai.knowledge.utils;

import org.apache.commons.lang3.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.Map;

/**
 * 文件处理工具类
 * 
 * @author ai
 * @date 2025-08-19
 */
public class FileUtil {

    /**
     * 文件格式映射
     */
    private static final Map<String, String> FILE_FORMAT_MAP = new HashMap<>();
    
    static {
        // 文档类型
        FILE_FORMAT_MAP.put("doc", "DOC");
        FILE_FORMAT_MAP.put("docx", "DOC");
        FILE_FORMAT_MAP.put("pdf", "PDF");
        FILE_FORMAT_MAP.put("txt", "DOC");
        FILE_FORMAT_MAP.put("rtf", "DOC");
        FILE_FORMAT_MAP.put("xlsx", "XLS");
        FILE_FORMAT_MAP.put("xls", "XLS");
        FILE_FORMAT_MAP.put("ppt", "DOC");
        FILE_FORMAT_MAP.put("pptx", "DOC");
        
        // 图片类型
        FILE_FORMAT_MAP.put("jpg", "JPG");
        FILE_FORMAT_MAP.put("jpeg", "JPG");
        FILE_FORMAT_MAP.put("png", "JPG");
        FILE_FORMAT_MAP.put("gif", "JPG");
        FILE_FORMAT_MAP.put("bmp", "JPG");
        FILE_FORMAT_MAP.put("svg", "JPG");
        FILE_FORMAT_MAP.put("webp", "JPG");
        
        // 代码类型
        FILE_FORMAT_MAP.put("java", "JAVA");
        FILE_FORMAT_MAP.put("js", "JAVA");
        FILE_FORMAT_MAP.put("ts", "JAVA");
        FILE_FORMAT_MAP.put("py", "JAVA");
        FILE_FORMAT_MAP.put("cpp", "JAVA");
        FILE_FORMAT_MAP.put("c", "JAVA");
        FILE_FORMAT_MAP.put("html", "JAVA");
        FILE_FORMAT_MAP.put("css", "JAVA");
        FILE_FORMAT_MAP.put("scss", "JAVA");
        FILE_FORMAT_MAP.put("sql", "JAVA");
        FILE_FORMAT_MAP.put("xml", "JAVA");
        FILE_FORMAT_MAP.put("json", "JAVA");
        FILE_FORMAT_MAP.put("yaml", "JAVA");
        FILE_FORMAT_MAP.put("yml", "JAVA");
        
        // Markdown类型
        FILE_FORMAT_MAP.put("md", "MD");
        FILE_FORMAT_MAP.put("markdown", "MD");
    }

    /**
     * 根据文件名获取文件格式
     * 
     * @param fileName 文件名
     * @return 文件格式
     */
    public static String getFileFormat(String fileName) {
        if (StringUtils.isBlank(fileName)) {
            return "OTHER";
        }
        
        String extension = getFileExtension(fileName).toLowerCase();
        return FILE_FORMAT_MAP.getOrDefault(extension, "OTHER");
    }

    /**
     * 获取文件扩展名
     * 
     * @param fileName 文件名
     * @return 文件扩展名
     */
    public static String getFileExtension(String fileName) {
        if (StringUtils.isBlank(fileName)) {
            return "";
        }
        
        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex > 0 && lastDotIndex < fileName.length() - 1) {
            return fileName.substring(lastDotIndex + 1);
        }
        return "";
    }

    /**
     * 判断是否为文本文件
     * 
     * @param fileName 文件名
     * @return 是否为文本文件
     */
    public static boolean isTextFile(String fileName) {
        String extension = getFileExtension(fileName).toLowerCase();
        return "md".equals(extension) || "txt".equals(extension) || 
               "java".equals(extension) || "js".equals(extension) || 
               "py".equals(extension) || "html".equals(extension) || 
               "css".equals(extension) || "sql".equals(extension) ||
               "xml".equals(extension) || "json".equals(extension) ||
               "yaml".equals(extension) || "yml".equals(extension);
    }

    /**
     * 读取文本文件内容
     * 
     * @param file 上传的文件
     * @return 文件内容
     */
    public static String readTextFileContent(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return "";
        }
        
        try {
            return new String(file.getBytes(), "UTF-8");
        } catch (IOException e) {
            return "文件读取失败: " + e.getMessage();
        }
    }

    /**
     * 生成文件默认内容
     * 
     * @param fileName 文件名
     * @param fileSize 文件大小
     * @return 默认内容
     */
    public static String generateDefaultContent(String fileName, long fileSize) {
        StringBuilder content = new StringBuilder();
        content.append("# ").append(fileName).append("\n\n");
        content.append("这是从文件 ").append(fileName).append(" 导入的内容。\n\n");
        content.append("## 文件信息\n");
        content.append("- 文件名: ").append(fileName).append("\n");
        content.append("- 文件大小: ").append(formatFileSize(fileSize)).append("\n");
        content.append("- 导入时间: ").append(new java.util.Date().toString()).append("\n\n");
        content.append("## 内容预览\n");
        
        if (isTextFile(fileName)) {
            content.append("该文件为文本文件，内容已被读取。");
        } else {
            content.append("该文件类型不支持内容预览，请下载后查看。");
        }
        
        return content.toString();
    }

    /**
     * 格式化文件大小
     * 
     * @param size 文件大小（字节）
     * @return 格式化后的文件大小
     */
    public static String formatFileSize(long size) {
        if (size <= 0) {
            return "0 B";
        }
        
        final String[] units = new String[]{"B", "KB", "MB", "GB", "TB"};
        int digitGroups = (int) (Math.log10(size) / Math.log10(1024));
        
        return new DecimalFormat("#,##0.#").format(size / Math.pow(1024, digitGroups)) + " " + units[digitGroups];
    }

    /**
     * 验证文件名是否合法
     * 
     * @param fileName 文件名
     * @return 是否合法
     */
    public static boolean isValidFileName(String fileName) {
        if (StringUtils.isBlank(fileName)) {
            return false;
        }
        
        // 检查文件名长度
        if (fileName.length() > 255) {
            return false;
        }
        
        // 检查是否包含非法字符
        String[] illegalChars = {"\\", "/", ":", "*", "?", "\"", "<", ">", "|"};
        for (String illegalChar : illegalChars) {
            if (fileName.contains(illegalChar)) {
                return false;
            }
        }
        
        return true;
    }

    /**
     * 生成文件描述
     * 
     * @param fileName 文件名
     * @param fileFormat 文件格式
     * @return 文件描述
     */
    public static String generateFileDescription(String fileName, String fileFormat) {
        StringBuilder description = new StringBuilder();
        description.append("文件名: ").append(fileName);
        
        String formatName = getFileFormatName(fileFormat);
        if (StringUtils.isNotBlank(formatName)) {
            description.append("，类型: ").append(formatName);
        }
        
        return description.toString();
    }

    /**
     * 获取文件格式的中文名称
     * 
     * @param fileFormat 文件格式
     * @return 中文名称
     */
    public static String getFileFormatName(String fileFormat) {
        if (StringUtils.isBlank(fileFormat)) {
            return "其他";
        }
        
        switch (fileFormat) {
            case "MD":
                return "Markdown文档";
            case "DOC":
                return "文档";
            case "PDF":
                return "PDF文档";
            case "XLS":
                return "表格";
            case "JPG":
                return "图片";
            case "JAVA":
                return "代码";
            default:
                return "其他";
        }
    }
}

