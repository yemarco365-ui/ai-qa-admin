-- 对话历史管理菜单配置
-- 注意：执行前请确保知识库管理主菜单已存在

-- 对话历史管理主菜单（放在主类目下）
INSERT INTO `sys_menu` (`menu_name`, `parent_id`, `order_num`, `path`, `component`, `is_frame`, `is_cache`, `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) 
VALUES ('对话历史管理', 0, 6, 'chatHistory', NULL, 1, 0, 'M', '0', '0', '', 'chat-dot-round', 'admin', NOW(), '', NULL, '对话历史管理目录');

-- 对话历史管理子菜单
INSERT INTO `sys_menu` (`menu_name`, `parent_id`, `order_num`, `path`, `component`, `is_frame`, `is_cache`, `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) 
VALUES ('对话历史', (SELECT `menu_id` FROM `sys_menu` WHERE `menu_name` = '对话历史管理'), 1, 'chatHistory', 'chatHistory/index', 1, 0, 'C', '0', '0', 'chatHistory:list', 'chat-dot-round', 'admin', NOW(), '', NULL, '对话历史管理菜单');

-- 对话历史管理权限按钮
INSERT INTO `sys_menu` (`menu_name`, `parent_id`, `order_num`, `path`, `component`, `is_frame`, `is_cache`, `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) 
VALUES 
('对话历史查询', (SELECT `menu_id` FROM `sys_menu` WHERE `menu_name` = '对话历史'), 1, '#', '', 1, 0, 'F', '0', '0', 'chatHistory:query', '#', 'admin', NOW(), '', NULL, ''),
('对话历史新增', (SELECT `menu_id` FROM `sys_menu` WHERE `menu_name` = '对话历史'), 2, '#', '', 1, 0, 'F', '0', '0', 'chatHistory:add', '#', 'admin', NOW(), '', NULL, ''),
('对话历史修改', (SELECT `menu_id` FROM `sys_menu` WHERE `menu_name` = '对话历史'), 3, '#', '', 1, 0, 'F', '0', '0', 'chatHistory:edit', '#', 'admin', NOW(), '', NULL, ''),
('对话历史删除', (SELECT `menu_id` FROM `sys_menu` WHERE `menu_name` = '对话历史'), 4, '#', '', 1, 0, 'F', '0', '0', 'chatHistory:remove', '#', 'admin', NOW(), '', NULL, ''),
('对话历史导出', (SELECT `menu_id` FROM `sys_menu` WHERE `menu_name` = '对话历史'), 5, '#', '', 1, 0, 'F', '0', '0', 'chatHistory:export', '#', 'admin', NOW(), '', NULL, '');

-- 验证菜单插入结果
SELECT 
    m1.menu_name as '主菜单',
    m2.menu_name as '子菜单',
    m2.path as '路径',
    m2.component as '组件',
    m2.perms as '权限标识'
FROM `sys_menu` m1
LEFT JOIN `sys_menu` m2 ON m1.menu_id = m2.parent_id
WHERE m1.menu_name = '对话历史管理'
ORDER BY m2.order_num;
