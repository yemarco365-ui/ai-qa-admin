# 对话历史管理模块部署说明

## 部署步骤

### 1. 数据库表创建
首先需要创建对话历史表，执行以下SQL：

```sql
-- 对话历史表
CREATE TABLE chat_history
(
    id          bigint auto_increment comment 'id' primary key,
    message     text                               not null comment '消息',
    messageType varchar(32)                        not null comment 'user/ai',
    appId       bigint                             not null comment '应用id',
    userId      bigint                             not null comment '创建用户id',
    createTime  datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    updateTime  datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    isDelete    tinyint  default 0                 not null comment '是否删除',
    INDEX idx_appId (appId),                       -- 提升基于应用的查询性能
    INDEX idx_createTime (createTime),             -- 提升基于时间的查询性能
    INDEX idx_appId_createTime (appId, createTime) -- 游标查询核心索引
) comment '对话历史' collate = utf8mb4_unicode_ci;
```

### 2. 菜单权限配置
执行菜单配置SQL脚本：

```bash
# 在MySQL中执行
source /path/to/chatHistory_menu.sql
```

或者手动执行以下SQL：

```sql
-- 对话历史管理子菜单（放在知识库管理下）
INSERT INTO `sys_menu` (`menu_name`, `parent_id`, `order_num`, `path`, `component`, `is_frame`, `is_cache`, `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) 
VALUES ('对话历史', (SELECT `menu_id` FROM `sys_menu` WHERE `menu_name` = '知识库管理'), 2, 'chatHistory', 'chatHistory/index', 1, 0, 'C', '0', '0', 'knowledge:chatHistory:list', 'chat-dot-round', 'admin', NOW(), '', NULL, '对话历史管理菜单');

-- 对话历史管理权限按钮
INSERT INTO `sys_menu` (`menu_name`, `parent_id`, `order_num`, `path`, `component`, `is_frame`, `is_cache`, `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) 
VALUES 
('对话历史查询', (SELECT `menu_id` FROM `sys_menu` WHERE `menu_name` = '对话历史'), 1, '#', '', 1, 0, 'F', '0', '0', 'knowledge:chatHistory:query', '#', 'admin', NOW(), '', NULL, ''),
('对话历史新增', (SELECT `menu_id` FROM `sys_menu` WHERE `menu_name` = '对话历史'), 2, '#', '', 1, 0, 'F', '0', '0', 'knowledge:chatHistory:add', '#', 'admin', NOW(), '', NULL, ''),
('对话历史修改', (SELECT `menu_id` FROM `sys_menu` WHERE `menu_name` = '对话历史'), 3, '#', '', 1, 0, 'F', '0', '0', 'knowledge:chatHistory:edit', '#', 'admin', NOW(), '', NULL, ''),
('对话历史删除', (SELECT `menu_id` FROM `sys_menu` WHERE `menu_name` = '对话历史'), 4, '#', '', 1, 0, 'F', '0', '0', 'knowledge:chatHistory:remove', '#', 'admin', NOW(), '', NULL, ''),
('对话历史导出', (SELECT `menu_id` FROM `sys_menu` WHERE `menu_name` = '对话历史'), 5, '#', '', 1, 0, 'F', '0', '0', 'knowledge:chatHistory:export', '#', 'admin', NOW(), '', NULL, '');
```

### 3. 前端文件部署
确保以下前端文件已正确放置：

```
ai-ui/src/views/chatHistory/
├── index.vue          # 主页面组件
└── README.md          # 说明文档

ai-ui/src/api/chatHistory/
└── index.js           # API接口定义
```

### 4. 后端接口实现
需要在后端实现以下接口：

- `GET /chatHistory/list` - 获取对话历史列表
- `GET /chatHistory/{id}` - 获取对话历史详情
- `POST /chatHistory` - 新增对话历史
- `PUT /chatHistory` - 修改对话历史
- `DELETE /chatHistory/{id}` - 删除对话历史
- `DELETE /chatHistory/batchDelete` - 批量删除对话历史
- `GET /chatHistory/app/list` - 获取应用列表

### 5. 权限分配
为需要访问对话历史管理的角色分配相应权限：

```sql
-- 为角色分配对话历史管理权限（示例：为admin角色分配权限）
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT 
    (SELECT `role_id` FROM `sys_role` WHERE `role_name` = 'admin'),
    `menu_id`
FROM `sys_menu` 
WHERE `menu_name` LIKE '%对话历史%';
```

## 验证部署

### 1. 菜单显示验证
登录系统后，在左侧菜单中应该能看到：
- 知识库管理
  - 文件管理
  - **对话历史** ← 新添加的菜单

### 2. 页面访问验证
点击"对话历史"菜单，应该能正常跳转到对话历史管理页面

### 3. 权限验证
- 普通用户：只能查看有权限的对话历史
- 管理员：可以查看所有对话历史，并进行增删改操作

## 常见问题

### 1. 菜单不显示
- 检查 `sys_menu` 表是否正确插入了菜单数据
- 检查用户角色是否有对应菜单的权限
- 检查菜单的 `visible` 和 `status` 字段是否为 '0'

### 2. 页面404错误
- 检查前端路由配置
- 检查组件文件路径是否正确
- 检查后端接口是否实现

### 3. 权限不足
- 检查角色菜单权限分配
- 检查用户角色分配
- 检查权限标识符是否正确

## 注意事项

1. **备份数据**：执行SQL前请备份数据库
2. **权限控制**：根据实际需求调整权限配置
3. **图标设置**：可以修改菜单图标，使用Element UI的图标库
4. **路径配置**：确保前端组件路径与菜单配置一致
5. **测试验证**：部署完成后请进行完整的功能测试
