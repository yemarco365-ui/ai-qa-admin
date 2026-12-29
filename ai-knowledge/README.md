# 知识库管理模块 (ai-knowledge)

## 模块介绍

知识库管理模块是一个完整的文件管理系统，支持文件的增删改查、搜索、统计等功能。

## 功能特性

- 📁 **文件管理**：支持多种文件格式的上传、编辑、删除
- 🔍 **智能搜索**：按文件名、格式等条件搜索文件
- 📊 **统计分析**：文件类型统计、使用情况分析
- 🔐 **权限控制**：基于角色的权限管理
- 📤 **数据导出**：支持Excel格式导出

## 技术架构

- **后端框架**：Spring Boot + MyBatis
- **数据库**：MySQL 8.0+
- **权限管理**：Spring Security
- **日志记录**：AOP + 自定义注解

## 快速开始

### 1. 数据库配置

执行 `src/main/resources/sql/knowledge.sql` 文件创建数据库表：

```sql
-- 创建知识库文件表
CREATE TABLE IF NOT EXISTS `files_vector` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `url` varchar(512) NOT NULL COMMENT '文件 url',
  `name` varchar(128) NOT NULL COMMENT '文件名称',
  `FileFormat` varchar(32) DEFAULT NULL COMMENT '文件格式',
  `userId` bigint NOT NULL COMMENT '创建用户 id',
  `content` LONGTEXT COMMENT '文件内容（用于Markdown等文本文件）',
  `description` varchar(500) COMMENT '文件描述',
  `createTime` datetime DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '创建时间',
  `editTime` datetime DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '编辑时间',
  `updateTime` datetime DEFAULT CURRENT_TIMESTAMP NOT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `isDelete` tinyint DEFAULT 0 NOT NULL COMMENT '是否删除',
  PRIMARY KEY (`id`),
  INDEX `idx_name` (`name`),
  INDEX `idx_userId` (`userId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='知识库文件表';
```

### 2. 菜单权限配置

系统会自动创建以下菜单结构：

```
知识库管理 (M)
└── 文件管理 (C)
    ├── 文件查询 (F)
    ├── 文件新增 (F)
    ├── 文件修改 (F)
    ├── 文件删除 (F)
    └── 文件导出 (F)
```

### 3. API接口

#### 文件管理接口

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 查询文件列表 | GET | `/knowledge/files/list` | 分页查询文件列表 |
| 查询文件详情 | GET | `/knowledge/files/{id}` | 根据ID查询文件详情 |
| 新增文件 | POST | `/knowledge/files` | 新增文件记录 |
| 修改文件 | PUT | `/knowledge/files` | 修改文件信息 |
| 删除文件 | DELETE | `/knowledge/files/{ids}` | 删除文件（支持批量） |
| 搜索文件 | GET | `/knowledge/files/search` | 按条件搜索文件 |
| 文件统计 | GET | `/knowledge/files/stats` | 获取文件统计信息 |
| 文件上传 | POST | `/knowledge/files/upload` | 文件上传接口 |
| 导出文件 | POST | `/knowledge/files/export` | 导出文件列表到Excel |

## 使用说明

### 前端集成

1. 确保前端路由已配置 `/knowledge` 路径
2. 前端API调用路径为 `/knowledge/files/*`
3. 权限控制基于 `knowledge:files:*` 权限标识

### 权限配置

用户需要具备以下权限才能访问相应功能：

- `knowledge:files:list` - 查看文件列表
- `knowledge:files:query` - 查询文件详情
- `knowledge:files:add` - 新增文件
- `knowledge:files:edit` - 编辑文件
- `knowledge:files:remove` - 删除文件
- `knowledge:files:export` - 导出文件

## 开发说明

### 项目结构

```
ai-knowledge/
├── src/main/java/com/ai/knowledge/
│   ├── controller/          # 控制器层
│   ├── service/            # 服务层
│   │   └── impl/          # 服务实现
│   ├── mapper/             # 数据访问层
│   └── domain/             # 实体类
├── src/main/resources/
│   ├── mapper/             # MyBatis映射文件
│   ├── sql/                # 数据库脚本
│   └── application.yml     # 配置文件
└── pom.xml                 # Maven配置
```

### 扩展功能

如需添加新功能，可以：

1. 在 `domain` 包中添加新的实体类
2. 在 `mapper` 包中添加数据访问接口
3. 在 `service` 包中添加业务逻辑
4. 在 `controller` 包中添加API接口

## 注意事项

1. **数据库连接**：确保数据库连接配置正确
2. **权限配置**：菜单和权限需要手动配置或执行SQL脚本
3. **文件上传**：当前版本仅支持文件信息记录，实际文件存储需要额外实现
4. **日志记录**：所有操作都会记录操作日志

## 版本信息

- **版本**：1.0.0
- **发布日期**：2025-08-19
- **兼容性**：Spring Boot 2.x, Java 8+

## 联系方式

如有问题或建议，请联系开发团队。
