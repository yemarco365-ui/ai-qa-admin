-- 知识库管理问题诊断脚本
-- 执行此脚本来诊断问题

-- 1. 检查表结构
SELECT '=== 检查 files_vector 表结构 ===' as info;
DESCRIBE `files_vector`;

-- 2. 检查是否有 content 和 description 字段
SELECT 
    COLUMN_NAME,
    DATA_TYPE,
    IS_NULLABLE,
    COLUMN_DEFAULT,
    COLUMN_COMMENT
FROM INFORMATION_SCHEMA.COLUMNS 
WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 'files_vector'
    AND COLUMN_NAME IN ('content', 'description');

-- 3. 检查菜单配置
SELECT '=== 检查菜单配置 ===' as info;
SELECT 
    `menu_id`,
    `menu_name`, 
    `parent_id`, 
    `path`, 
    `component`,
    `menu_type`,
    `visible`,
    `status`
FROM `sys_menu` 
WHERE `menu_name` LIKE '%知识库%' OR `menu_name` LIKE '%文件%' 
ORDER BY `parent_id`, `order_num`;

-- 4. 检查重复菜单
SELECT '=== 检查重复菜单 ===' as info;
SELECT 
    `menu_name`,
    COUNT(*) as count
FROM `sys_menu` 
WHERE `menu_name` LIKE '%知识库%' OR `menu_name` LIKE '%文件%'
GROUP BY `menu_name`
HAVING COUNT(*) > 1;

-- 5. 检查权限配置
SELECT '=== 检查权限配置 ===' as info;
SELECT 
    `perms`,
    COUNT(*) as count
FROM `sys_menu` 
WHERE `perms` LIKE 'knowledge:files:%'
GROUP BY `perms`;

-- 6. 检查用户角色权限
SELECT '=== 检查用户角色权限 ===' as info;
SELECT 
    u.user_name,
    r.role_name,
    m.perms
FROM sys_user u
JOIN sys_user_role ur ON u.user_id = ur.user_id
JOIN sys_role r ON ur.role_id = r.role_id
JOIN sys_role_menu rm ON r.role_id = rm.role_id
JOIN sys_menu m ON rm.menu_id = m.menu_id
WHERE m.perms LIKE 'knowledge:files:%'
    AND u.user_name = 'admin';  -- 替换为你的用户名

-- 7. 检查前端路由配置
SELECT '=== 前端路由检查 ===' as info;
SELECT 
    `path`,
    `component`,
    `menu_type`
FROM `sys_menu` 
WHERE `path` = 'knowledge' OR `component` LIKE '%knowledge%';
