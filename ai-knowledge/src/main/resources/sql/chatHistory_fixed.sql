-- 对话历史管理模块修复版部署脚本
-- 执行前请备份数据库！

-- =============================================
-- 1. 创建对话历史表
-- =============================================
CREATE TABLE IF NOT EXISTS `chat_history` (
    `id`          bigint auto_increment comment 'id' primary key,
    `message`     text                               not null comment '消息',
    `messageType` varchar(32)                        not null comment 'user/ai',
    `appId`       bigint                             not null comment '应用id',
    `userId`      bigint                             not null comment '创建用户id',
    `createTime`  datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    `updateTime`  datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    `isDelete`    tinyint  default 0                 not null comment '是否删除',
    INDEX `idx_appId` (`appId`),                       -- 提升基于应用的查询性能
    INDEX `idx_createTime` (`createTime`),             -- 提升基于时间的查询性能
    INDEX `idx_appId_createTime` (`appId`, `createTime`) -- 游标查询核心索引
) comment '对话历史' collate = utf8mb4_unicode_ci;

-- =============================================
-- 2. 插入示例数据（可选）
-- =============================================
INSERT INTO `chat_history` (`message`, `messageType`, `appId`, `userId`, `createTime`, `updateTime`, `isDelete`) VALUES
('你好，请问有什么可以帮助你的吗？', 'ai', 1, 1, NOW(), NOW(), 0),
('我想了解一下知识库的功能', 'user', 1, 1, NOW(), NOW(), 0),
('知识库可以帮助您管理和查询各种文档资料', 'ai', 1, 1, NOW(), NOW(), 0),
('谢谢，我明白了', 'user', 1, 1, NOW(), NOW(), 0);

-- =============================================
-- 3. 菜单权限配置（修复版）
-- =============================================

-- 清理可能存在的旧菜单数据
DELETE FROM `sys_menu` WHERE `menu_name` = '对话历史管理' AND `parent_id` = 0;
DELETE FROM `sys_menu` WHERE `menu_name` = '对话历史' AND `parent_id` IN (
    SELECT `menu_id` FROM (SELECT `menu_id` FROM `sys_menu` WHERE `menu_name` = '对话历史管理') AS temp
);

-- 第一步：创建对话历史管理主菜单
INSERT INTO `sys_menu` (`menu_name`, `parent_id`, `order_num`, `path`, `component`, `is_frame`, `is_cache`, `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) 
VALUES ('对话历史管理', 0, 6, 'chatHistory', NULL, 1, 0, 'M', '0', '0', '', 'chat-dot-round', 'admin', NOW(), '', NULL, '对话历史管理目录');

-- 第二步：获取主菜单ID
SET @chatHistoryMainMenuId = (SELECT `menu_id` FROM `sys_menu` WHERE `menu_name` = '对话历史管理' AND `parent_id` = 0);

-- 第三步：创建对话历史子菜单
INSERT INTO `sys_menu` (`menu_name`, `parent_id`, `order_num`, `path`, `component`, `is_frame`, `is_cache`, `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) 
VALUES ('对话历史', @chatHistoryMainMenuId, 1, 'chatHistory', 'chatHistory/index', 1, 0, 'C', '0', '0', 'chatHistory:list', 'chat-dot-round', 'admin', NOW(), '', NULL, '对话历史管理菜单');

-- 第四步：获取子菜单ID
SET @chatHistoryMenuId = (SELECT `menu_id` FROM `sys_menu` WHERE `menu_name` = '对话历史' AND `parent_id` = @chatHistoryMainMenuId);

-- 第五步：创建权限按钮
INSERT INTO `sys_menu` (`menu_name`, `parent_id`, `order_num`, `path`, `component`, `is_frame`, `is_cache`, `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) 
VALUES 
('对话历史查询', @chatHistoryMenuId, 1, '#', '', 1, 0, 'F', '0', '0', 'chatHistory:query', '#', 'admin', NOW(), '', NULL, ''),
('对话历史新增', @chatHistoryMenuId, 2, '#', '', 1, 0, 'F', '0', '0', 'chatHistory:add', '#', 'admin', NOW(), '', NULL, ''),
('对话历史修改', @chatHistoryMenuId, 3, '#', '', 1, 0, 'F', '0', '0', 'chatHistory:edit', '#', 'admin', NOW(), '', NULL, ''),
('对话历史删除', @chatHistoryMenuId, 4, '#', '', 1, 0, 'F', '0', '0', 'chatHistory:remove', '#', 'admin', NOW(), '', NULL, ''),
('对话历史导出', @chatHistoryMenuId, 5, '#', '', 1, 0, 'F', '0', '0', 'chatHistory:export', '#', 'admin', NOW(), '', NULL, '');

-- =============================================
-- 4. 为admin角色分配权限
-- =============================================

-- 获取admin角色ID
SET @adminRoleId = (SELECT `role_id` FROM `sys_role` WHERE `role_name` = 'admin' LIMIT 1);

-- 为admin角色分配对话历史管理权限
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT @adminRoleId, `menu_id`
FROM `sys_menu` 
WHERE `menu_name` LIKE '%对话历史%'
AND NOT EXISTS (
    SELECT 1 FROM `sys_role_menu` rm 
    WHERE rm.`role_id` = @adminRoleId AND rm.`menu_id` = `sys_menu`.`menu_id`
);

-- =============================================
-- 5. 验证部署结果
-- =============================================

-- 查看主菜单
SELECT '主菜单信息' as '验证项目';
SELECT * FROM `sys_menu` WHERE `menu_name` = '对话历史管理';

-- 查看子菜单
SELECT '子菜单信息' as '验证项目';
SELECT * FROM `sys_menu` WHERE `menu_name` = '对话历史';

-- 查看菜单结构
SELECT '菜单结构' as '验证项目';
SELECT 
    m1.menu_name as '主菜单',
    m2.menu_name as '子菜单',
    m2.path as '路径',
    m2.component as '组件',
    m2.perms as '权限标识',
    m2.order_num as '排序'
FROM `sys_menu` m1
LEFT JOIN `sys_menu` m2 ON m1.menu_id = m2.parent_id
WHERE m1.menu_name = '对话历史管理'
ORDER BY m2.order_num;

-- 查看权限按钮
SELECT '权限按钮' as '验证项目';
SELECT 
    m1.menu_name as '菜单',
    m2.menu_name as '按钮',
    m2.perms as '权限标识'
FROM `sys_menu` m1
JOIN `sys_menu` m2 ON m1.menu_id = m2.parent_id
WHERE m1.menu_name = '对话历史'
ORDER BY m2.order_num;

-- 查看角色权限分配
SELECT '角色权限分配' as '验证项目';
SELECT 
    r.role_name as '角色',
    m.menu_name as '菜单',
    m.perms as '权限标识'
FROM `sys_role` r
JOIN `sys_role_menu` rm ON r.role_id = rm.role_id
JOIN `sys_menu` m ON rm.menu_id = m.menu_id
WHERE m.menu_name LIKE '%对话历史%'
ORDER BY r.role_name, m.order_num;

-- 查看表结构
SELECT '表结构' as '验证项目';
DESCRIBE `chat_history`;

-- 查看示例数据
SELECT '示例数据' as '验证项目';
SELECT * FROM `chat_history` LIMIT 5;

-- =============================================
-- 部署完成提示
-- =============================================
SELECT '对话历史管理模块部署完成！' as '部署状态';
SELECT '请重启前端应用以使菜单生效' as '注意事项';
SELECT '请确保后端接口已实现' as '下一步';
