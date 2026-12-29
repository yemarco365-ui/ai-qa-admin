# 对话历史管理模块

## 模块概述

对话历史管理模块提供了完整的对话记录管理功能，包括查询、筛选、删除、导出等操作。该模块采用标准的Spring Boot + MyBatis架构，遵循若依框架的开发规范。

## 功能特性

### 核心功能
- **对话历史查询**：支持按消息内容、类型、会话ID、用户、时间等条件筛选
- **对话历史管理**：支持新增、修改、删除、批量删除操作
- **会话管理**：支持按会话ID查询完整对话流程
- **数据导出**：支持Excel格式导出对话历史数据
- **权限控制**：基于Spring Security的细粒度权限控制

### 技术特性
- **分页查询**：支持分页显示和条件筛选
- **软删除**：采用逻辑删除，保护数据安全
- **审计日志**：记录所有关键操作的日志信息
- **数据验证**：前端和后端双重数据验证

## 项目结构

```
ai-chathistory/
├── src/main/java/com/ai/chathistory/
│   ├── controller/           # 控制器层
│   │   └── ChatHistoryController.java
│   ├── service/             # 服务层
│   │   ├── IChatHistoryService.java
│   │   └── impl/
│   │       └── ChatHistoryServiceImpl.java
│   ├── mapper/              # 数据访问层
│   │   └── ChatHistoryMapper.java
│   └── domain/              # 实体类
│       ├── ChatHistory.java
│       └── ChatHistoryQuery.java
├── src/main/resources/
│   ├── mapper/              # MyBatis映射文件
│   │   └── ChatHistoryMapper.xml
└── README.md
```

## API接口

### 对话历史管理接口

#### 1. 查询对话历史列表
- **URL**: `GET /chatHistory/list`
- **权限**: `chatHistory:list`
- **参数**: 
  - `message`: 消息内容（模糊查询）
  - `messageType`: 消息类型（user/ai）
  - `appId`: 会话ID
  - `userId`: 用户ID
  - `startTime`: 开始时间
  - `endTime`: 结束时间
  - `pageNum`: 页码
  - `pageSize`: 每页大小

#### 2. 获取对话历史详情
- **URL**: `GET /chatHistory/{id}`
- **权限**: `chatHistory:query`

#### 3. 新增对话历史
- **URL**: `POST /chatHistory`
- **权限**: `chatHistory:add`
- **参数**: ChatHistory对象

#### 4. 修改对话历史
- **URL**: `PUT /chatHistory`
- **权限**: `chatHistory:edit`
- **参数**: ChatHistory对象

#### 5. 删除对话历史
- **URL**: `DELETE /chatHistory/{ids}`
- **权限**: `chatHistory:remove`

#### 6. 导出对话历史
- **URL**: `POST /chatHistory/export`
- **权限**: `chatHistory:export`

#### 7. 按时间范围查询
- **URL**: `GET /chatHistory/timeRange`
- **权限**: `chatHistory:query`
- **参数**: `startTime`, `endTime`

#### 8. 根据会话ID查询对话历史
- **URL**: `GET /chatHistory/session/{appId}`
- **权限**: `chatHistory:query`
- **说明**: 获取指定会话ID的完整对话流程

#### 9. 获取所有会话ID列表
- **URL**: `GET /chatHistory/sessions`
- **权限**: `chatHistory:query`
- **说明**: 获取系统中所有会话ID

#### 10. 获取统计信息
- **URL**: `GET /chatHistory/stats`
- **权限**: `chatHistory:query`
- **返回**: 总对话数量、会话数量等统计信息

## 数据库设计

### 对话历史表 (chat_history)
| 字段名 | 类型 | 说明 | 索引 |
|--------|------|------|------|
| id | bigint | 主键ID | 主键 |
| message | text | 消息内容 | - |
| messageType | varchar(32) | 消息类型(user/ai) | idx_messageType |
| appId | bigint | 会话ID | idx_appId |
| userId | bigint | 用户ID | idx_userId |
| createTime | datetime | 创建时间 | idx_createTime |
| updateTime | datetime | 更新时间 | - |
| isDelete | tinyint | 是否删除(0-否,1-是) | - |

## 会话管理说明

### 会话ID (appId) 的作用
- **会话标识**：每个对话会话都有唯一的会话ID
- **对话流程**：同一会话ID下的消息按时间顺序组成完整对话
- **数据组织**：可以按会话维度查询和管理对话数据

### 会话查询示例
```sql
-- 查询会话ID为123的所有对话
SELECT * FROM chat_history WHERE appId = 123 ORDER BY createTime ASC;

-- 获取所有会话ID
SELECT DISTINCT appId FROM chat_history WHERE isDelete = 0;
```

## 部署说明

### 1. 数据库初始化
执行以下SQL脚本：
```sql
-- 创建对话历史表
source /path/to/chatHistory_fixed.sql
```

### 2. 菜单权限配置
执行菜单配置脚本：
```sql
source /path/to/chatHistory_fixed.sql
```

### 3. 启动应用
确保以下依赖已配置：
- Spring Boot 2.x
- MyBatis
- MySQL驱动
- 若依框架核心依赖

## 权限配置

### 菜单权限
- **主菜单**: 对话历史管理
- **子菜单**: 对话历史
- **功能权限**: 查询、新增、修改、删除、导出

### 权限标识符
- `chatHistory:list` - 对话历史列表
- `chatHistory:query` - 对话历史查询
- `chatHistory:add` - 对话历史新增
- `chatHistory:edit` - 对话历史修改
- `chatHistory:remove` - 对话历史删除
- `chatHistory:export` - 对话历史导出

## 开发规范

### 代码规范
- 遵循阿里巴巴Java开发手册
- 使用统一的命名规范
- 添加完整的注释和文档
- 遵循RESTful API设计规范

### 安全规范
- 所有接口都需要权限验证
- 使用参数验证防止SQL注入
- 记录关键操作日志
- 支持数据软删除

## 扩展功能

### 已实现功能
- 基础CRUD操作
- 分页查询和条件筛选
- 会话管理功能
- 数据导出功能
- 权限控制

### 可扩展功能
- 对话内容分析
- 用户行为统计
- 会话质量评估
- 实时监控告警
- 数据备份恢复
- 多语言支持

## 技术支持

如有问题，请检查：
1. 数据库连接配置
2. 权限配置是否正确
3. 依赖是否完整
4. 日志输出信息

## 版本信息

- **版本**: 1.0.0
- **发布日期**: 2024-01-XX
- **兼容性**: Spring Boot 2.x, Java 8+
- **数据库**: MySQL 5.7+
