package com.ai.knowledge.domain.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 文件上传DTO
 * 
 * @author ai
 * @date 2025-08-19
 */
public class FileUploadDto {

    /** 文件名称 */
    @NotBlank(message = "文件名称不能为空")
    @Size(max = 128, message = "文件名称长度不能超过128个字符")
    private String name;

    /** 文件URL */
    @NotBlank(message = "文件URL不能为空")
    @Size(max = 512, message = "文件URL长度不能超过512个字符")
    private String url;

    /** 文件格式 */
    private String fileFormat;

    /** 文件内容 */
    private String content;

    /** 文件描述 */
    @Size(max = 500, message = "文件描述长度不能超过500个字符")
    private String description;

    /** 文件大小（字节） */
    private Long fileSize;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getFileFormat() {
        return fileFormat;
    }

    public void setFileFormat(String fileFormat) {
        this.fileFormat = fileFormat;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }

    @Override
    public String toString() {
        return "FileUploadDto{" +
                "name='" + name + '\'' +
                ", url='" + url + '\'' +
                ", fileFormat='" + fileFormat + '\'' +
                ", content='" + content + '\'' +
                ", description='" + description + '\'' +
                ", fileSize=" + fileSize +
                '}';
    }
}
