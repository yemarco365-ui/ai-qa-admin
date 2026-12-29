-- 知识库文件表
CREATE TABLE IF NOT EXISTS `files_vector` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `url` varchar(512) NOT NULL COMMENT '文件 url',
  `name` varchar(128) NOT NULL COMMENT '文件名称',
  `FileFormat` varchar(32) DEFAULT NULL COMMENT '文件格式',
  `userId` bigint NOT NULL COMMENT '创建用户 id',
  `createTime` datetime DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '创建时间',
  `editTime` datetime DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '编辑时间',
  `updateTime` datetime DEFAULT CURRENT_TIMESTAMP NOT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `isDelete` tinyint DEFAULT 0 NOT NULL COMMENT '是否删除',
  PRIMARY KEY (`id`),
  INDEX `idx_name` (`name`),
  INDEX `idx_userId` (`userId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='知识库文件表';

-- 插入示例数据
INSERT INTO `files_vector` (`url`, `name`, `FileFormat`, `userId`, `createTime`, `editTime`, `updateTime`, `isDelete`) VALUES
('https://example.com/files/document1.pdf', '项目需求文档.pdf', 'PDF', 1, NOW(), NOW(), NOW(), 0),
('https://example.com/files/image1.jpg', '系统架构图.jpg', 'JPG', 1, NOW(), NOW(), NOW(), 0),
('https://example.com/files/code1.java', '用户管理模块.java', 'JAVA', 1, NOW(), NOW(), NOW(), 0),
('https://example.com/files/excel1.xlsx', '数据统计表.xlsx', 'XLSX', 1, NOW(), NOW(), NOW(), 0);

-- 菜单权限配置
-- 知识库管理主菜单
INSERT INTO `sys_menu` (`menu_name`, `parent_id`, `order_num`, `path`, `component`, `is_frame`, `is_cache`, `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) 
VALUES ('知识库管理', 0, 5, 'knowledge', NULL, 1, 0, 'M', '0', '0', '', 'folder', 'admin', NOW(), '', NULL, '知识库管理目录');

-- 文件管理子菜单
INSERT INTO `sys_menu` (`menu_name`, `parent_id`, `order_num`, `path`, `component`, `is_frame`, `is_cache`, `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) 
VALUES ('文件管理', (SELECT `menu_id` FROM `sys_menu` WHERE `menu_name` = '知识库管理'), 1, 'files', 'knowledge/index', 1, 0, 'C', '0', '0', 'knowledge:files:list', 'document', 'admin', NOW(), '', NULL, '文件管理菜单');

-- 权限按钮
INSERT INTO `sys_menu` (`menu_name`, `parent_id`, `order_num`, `path`, `component`, `is_frame`, `is_cache`, `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) 
VALUES 
('文件查询', (SELECT `menu_id` FROM `sys_menu` WHERE `menu_name` = '文件管理'), 1, '#', '', 1, 0, 'F', '0', '0', 'knowledge:files:query', '#', 'admin', NOW(), '', NULL, ''),
('文件新增', (SELECT `menu_id` FROM `sys_menu` WHERE `menu_name` = '文件管理'), 2, '#', '', 1, 0, 'F', '0', '0', 'knowledge:files:add', '#', 'admin', NOW(), '', NULL, ''),
('文件修改', (SELECT `menu_id` FROM `sys_menu` WHERE `menu_name` = '文件管理'), 3, '#', '', 1, 0, 'F', '0', '0', 'knowledge:files:edit', '#', 'admin', NOW(), '', NULL, ''),
('文件删除', (SELECT `menu_id` FROM `sys_menu` WHERE `menu_name` = '文件管理'), 4, '#', '', 1, 0, 'F', '0', '0', 'knowledge:files:remove', '#', 'admin', NOW(), '', NULL, ''),
('文件导出', (SELECT `menu_id` FROM `sys_menu` WHERE `menu_name` = '文件管理'), 5, '#', '', 1, 0, 'F', '0', '0', 'knowledge:files:export', '#', 'admin', NOW(), '', NULL, '');
