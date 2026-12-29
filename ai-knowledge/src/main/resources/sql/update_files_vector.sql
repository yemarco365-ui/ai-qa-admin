-- 为 files_vector 表添加新字段
-- 执行时间：2025-08-19

-- 添加 content 字段（文件内容，用于Markdown等文本文件）
ALTER TABLE `files_vector` 
ADD COLUMN `content` LONGTEXT COMMENT '文件内容（用于Markdown等文本文件）' AFTER `userId`;

-- 添加 description 字段（文件描述）
ALTER TABLE `files_vector` 
ADD COLUMN `description` VARCHAR(500) COMMENT '文件描述' AFTER `content`;

-- 更新现有记录的字段值（可选）
-- UPDATE `files_vector` SET `content` = '', `description` = '' WHERE `content` IS NULL;

-- 验证字段是否添加成功
-- DESCRIBE `files_vector`;
