-- 知识库文件表增强版SQL
-- 确保表结构与实体类完全匹配

-- 如果表存在，先删除（可选，根据实际情况决定）
-- DROP TABLE IF EXISTS files_vector;

-- 创建知识库文件表
CREATE TABLE IF NOT EXISTS files_vector (
    id           BIGINT AUTO_INCREMENT COMMENT 'id' PRIMARY KEY,
    url          VARCHAR(512)                       NOT NULL COMMENT '文件 url',
    name         VARCHAR(128)                       NOT NULL COMMENT '文件名称',
    FileFormat   VARCHAR(32)                        NULL COMMENT '文件格式',
    userId       BIGINT                             NOT NULL COMMENT '创建用户 id',
    content      TEXT                               NULL COMMENT '文件内容（用于Markdown等文本文件）',
    description  VARCHAR(500)                       NULL COMMENT '文件描述',
    createTime   DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '创建时间',
    editTime     DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '编辑时间',
    updateTime   DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    isDelete     TINYINT  DEFAULT 0                 NOT NULL COMMENT '是否删除',
    INDEX idx_name (name),                         -- 提升基于文件名称的查询性能
    INDEX idx_userId (userId),                     -- 提升基于用户 ID 的查询性能
    INDEX idx_fileFormat (FileFormat),             -- 提升基于文件格式的查询性能
    INDEX idx_createTime (createTime),             -- 提升基于创建时间的查询性能
    INDEX idx_isDelete (isDelete)                  -- 提升基于删除状态的查询性能
) COMMENT '知识库文件表' COLLATE = utf8mb4_unicode_ci;

-- 如果表已存在但缺少字段，添加字段（根据实际情况取消注释）
-- ALTER TABLE files_vector ADD COLUMN content TEXT NULL COMMENT '文件内容（用于Markdown等文本文件）';
-- ALTER TABLE files_vector ADD COLUMN description VARCHAR(500) NULL COMMENT '文件描述';

-- 如果表已存在但缺少索引，添加索引（根据实际情况取消注释）
-- ALTER TABLE files_vector ADD INDEX idx_fileFormat (FileFormat);
-- ALTER TABLE files_vector ADD INDEX idx_createTime (createTime);
-- ALTER TABLE files_vector ADD INDEX idx_isDelete (isDelete);

-- 插入示例数据（可选）
INSERT INTO files_vector (url, name, FileFormat, userId, content, description, createTime, editTime, isDelete) VALUES
('file://example1.md', '示例文档.md', 'MD', 1, '# 示例文档\n\n这是一个示例Markdown文档。', '这是一个示例Markdown文档', NOW(), NOW(), 0),
('file://example2.pdf', '用户手册.pdf', 'PDF', 1, '', 'PDF格式的用户手册', NOW(), NOW(), 0),
('file://example3.java', 'HelloWorld.java', 'JAVA', 1, 'public class HelloWorld {\n    public static void main(String[] args) {\n        System.out.println("Hello, World!");\n    }\n}', 'Java示例代码', NOW(), NOW(), 0),
('file://example4.png', '系统架构图.png', 'JPG', 1, '', '系统架构设计图', NOW(), NOW(), 0),
('file://example5.xlsx', '数据统计表.xlsx', 'XLS', 1, '', 'Excel格式的数据统计表', NOW(), NOW(), 0)
ON DUPLICATE KEY UPDATE 
    url = VALUES(url),
    name = VALUES(name),
    FileFormat = VALUES(FileFormat),
    content = VALUES(content),
    description = VALUES(description),
    updateTime = NOW();

-- 查询语句测试
SELECT 
    id,
    name,
    FileFormat,
    userId,
    LEFT(content, 50) as content_preview,
    description,
    createTime
FROM files_vector 
WHERE isDelete = 0 
ORDER BY createTime DESC
LIMIT 10;

-- 统计查询测试
SELECT 
    FileFormat as fileFormat,
    COUNT(*) as fileCount,
    MAX(createTime) as lastUploadTime
FROM files_vector 
WHERE isDelete = 0 
GROUP BY FileFormat
ORDER BY fileCount DESC;
