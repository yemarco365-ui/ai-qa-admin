-- 完整的知识库管理数据库更新脚本
-- 执行时间：2025-08-19

-- 1. 为 files_vector 表添加新字段
ALTER TABLE `files_vector` 
ADD COLUMN IF NOT EXISTS `content` LONGTEXT COMMENT '文件内容（用于Markdown等文本文件）' AFTER `userId`;

ALTER TABLE `files_vector` 
ADD COLUMN IF NOT EXISTS `description` VARCHAR(500) COMMENT '文件描述' AFTER `content`;

-- 2. 检查并清理重复的菜单配置
-- 删除可能重复的知识库管理菜单
DELETE FROM `sys_menu` WHERE `menu_name` = '知识库管理' AND `parent_id` = 0;

-- 3. 重新创建菜单配置
-- 知识库管理主菜单
INSERT INTO `sys_menu` (`menu_name`, `parent_id`, `order_num`, `path`, `component`, `is_frame`, `is_cache`, `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) 
VALUES ('知识库管理', 0, 5, 'knowledge', NULL, 1, 0, 'M', '0', '0', '', 'folder', 'admin', NOW(), '', NULL, '知识库管理目录');

-- 获取知识库管理菜单ID
SET @knowledge_menu_id = LAST_INSERT_ID();

-- 文件管理子菜单
INSERT INTO `sys_menu` (`menu_name`, `parent_id`, `order_num`, `path`, `component`, `is_frame`, `is_cache`, `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) 
VALUES ('文件管理', @knowledge_menu_id, 1, 'files', 'knowledge/index', 1, 0, 'C', '0', '0', 'knowledge:files:list', 'document', 'admin', NOW(), '', NULL, '文件管理菜单');

-- 获取文件管理菜单ID
SET @files_menu_id = LAST_INSERT_ID();

-- 权限按钮
INSERT INTO `sys_menu` (`menu_name`, `parent_id`, `order_num`, `path`, `component`, `is_frame`, `is_cache`, `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) 
VALUES 
('文件查询', @files_menu_id, 1, '#', '', 1, 0, 'F', '0', '0', 'knowledge:files:query', '#', 'admin', NOW(), '', NULL, ''),
('文件新增', @files_menu_id, 2, '#', '', 1, 0, 'F', '0', '0', 'knowledge:files:add', '#', 'admin', NOW(), '', NULL, ''),
('文件修改', @files_menu_id, 3, '#', '', 1, 0, 'F', '0', '0', 'knowledge:files:edit', '#', 'admin', NOW(), '', NULL, ''),
('文件删除', @files_menu_id, 4, '#', '', 1, 0, 'F', '0', '0', 'knowledge:files:remove', '#', 'admin', NOW(), '', NULL, ''),
('文件导出', @files_menu_id, 5, '#', '', 1, 0, 'F', '0', '0', 'knowledge:files:export', '#', 'admin', NOW(), '', NULL, '');

-- 4. 验证更新结果
SELECT '数据库更新完成！' as message;

-- 验证表结构
DESCRIBE `files_vector`;

-- 验证菜单配置
SELECT `menu_name`, `parent_id`, `path`, `component` FROM `sys_menu` WHERE `menu_name` LIKE '%知识库%' OR `menu_name` LIKE '%文件%' ORDER BY `parent_id`, `order_num`;
