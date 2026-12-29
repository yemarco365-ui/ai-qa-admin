-- 创建知识库文件表
-- 运行此脚本前请确保已连接到 ry-vue 数据库

-- 1. 检查表是否存在，如果存在则删除
DROP TABLE IF EXISTS files_vector;

-- 2. 创建表
CREATE TABLE files_vector (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    url VARCHAR(500) COMMENT '文件URL',
    name VARCHAR(255) NOT NULL COMMENT '文件名称',
    file_format VARCHAR(50) COMMENT '文件格式',
    user_id BIGINT COMMENT '创建用户ID',
    content LONGTEXT COMMENT '文件内容（用于Markdown等文本文件）',
    description VARCHAR(1000) COMMENT '文件描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    edit_time DATETIME DEFAULT NULL COMMENT '编辑时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_delete TINYINT DEFAULT 0 COMMENT '是否删除（0-未删除，1-已删除）',
    create_by VARCHAR(64) DEFAULT '' COMMENT '创建者',
    update_by VARCHAR(64) DEFAULT '' COMMENT '更新者',
    remark VARCHAR(500) DEFAULT NULL COMMENT '备注',

    INDEX idx_user_id (user_id),
    INDEX idx_file_format (file_format),
    INDEX idx_create_time (create_time),
    INDEX idx_is_delete (is_delete)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='知识库文件表';

-- 3. 插入一些测试数据
INSERT INTO files_vector (name, url, file_format, user_id, description, content) VALUES
('测试文档.md', 'https://example.com/test.md', 'md', 1, '这是一个测试文档', '# 测试文档\n这是测试内容'),
('用户手册.pdf', 'https://example.com/manual.pdf', 'pdf', 1, '系统用户手册', 'PDF文件内容'),
('配置说明.txt', 'https://example.com/config.txt', 'txt', 2, '系统配置说明', '配置文件内容');

-- 4. 查看表结构和数据
SELECT '表创建成功' AS 状态;
DESCRIBE files_vector;
SELECT COUNT(*) AS 总记录数 FROM files_vector;


