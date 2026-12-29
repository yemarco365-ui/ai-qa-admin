# 对话历史管理模块变更日志

## 版本 1.0.0 - 2024-01-XX

### 🎯 主要变更

#### 菜单结构调整
- **之前**：对话历史管理作为知识库管理的子菜单
- **现在**：对话历史管理作为独立的主菜单，与知识库管理平级

#### 权限标识符更新
- **之前**：`knowledge:chatHistory:*`
- **现在**：`chatHistory:*`

### 📋 新的菜单结构

```
系统管理
├── 用户管理
├── 角色管理
├── 菜单管理
├── 部门管理
├── 岗位管理
├── 字典管理
├── 参数设置
├── 通知公告
├── 日志管理
├── 知识库管理
│   └── 文件管理
├── **对话历史管理** ← 新增主菜单
│   └── 对话历史
└── 系统监控
    ├── 在线用户
    ├── 定时任务
    ├── 数据监控
    ├── 服务监控
    └── 缓存监控
```

### 🔧 权限配置

#### 主菜单权限
- **菜单名称**：对话历史管理
- **权限标识**：无（目录级别）
- **菜单类型**：M（目录）

#### 子菜单权限
- **菜单名称**：对话历史
- **权限标识**：`chatHistory:list`
- **菜单类型**：C（菜单）

#### 功能权限
- **查询权限**：`chatHistory:query`
- **新增权限**：`chatHistory:add`
- **修改权限**：`chatHistory:edit`
- **删除权限**：`chatHistory:remove`
- **导出权限**：`chatHistory:export`

### 📁 文件结构

```
ai-knowledge/src/main/resources/sql/
├── chatHistory_menu.sql          # 菜单配置脚本
├── chatHistory_complete.sql      # 完整部署脚本
├── README_Deployment.md          # 部署说明文档
└── CHANGELOG.md                  # 变更日志（本文件）

ai-ui/src/
├── views/chatHistory/
│   ├── index.vue                 # 主页面组件
│   └── README.md                 # 使用说明
└── api/chatHistory/
    └── index.js                  # API接口定义
```

### 🚀 部署步骤

1. **执行完整部署脚本**
   ```bash
   source /path/to/chatHistory_complete.sql
   ```

2. **验证菜单结构**
   - 检查主菜单是否显示
   - 检查子菜单是否正常
   - 检查权限是否分配正确

3. **重启前端应用**
   - 使菜单配置生效

### ⚠️ 注意事项

1. **权限标识符变更**：从 `knowledge:chatHistory:*` 改为 `chatHistory:*`
2. **菜单层级变更**：从二级菜单变为一级菜单
3. **排序位置**：设置为6，在知识库管理之后
4. **图标设置**：使用 `chat-dot-round` 图标

### 🔍 验证方法

执行以下SQL验证部署结果：

```sql
-- 查看主菜单
SELECT * FROM `sys_menu` WHERE `menu_name` = '对话历史管理';

-- 查看子菜单
SELECT * FROM `sys_menu` WHERE `parent_id` IN (
    SELECT `menu_id` FROM `sys_menu` WHERE `menu_name` = '对话历史管理'
);

-- 查看权限按钮
SELECT * FROM `sys_menu` WHERE `menu_name` LIKE '%对话历史%' AND `menu_type` = 'F';
```

### 📞 技术支持

如有问题，请检查：
1. 菜单数据是否正确插入
2. 权限是否正确分配
3. 前端组件路径是否正确
4. 后端接口是否实现
