# 知识库管理后端 - AI Knowledge Backend

## 📁 项目结构

```
ai-knowledge/
├── src/main/java/com/ai/knowledge/
│   ├── controller/
│   │   └── FilesVectorController.java    # REST API控制器
│   ├── domain/
│   │   ├── FilesVector.java               # 文件实体类
│   │   └── dto/
│   │       └── FileUploadDto.java         # 文件上传DTO
│   ├── mapper/
│   │   └── FilesVectorMapper.java         # MyBatis映射接口
│   ├── service/
│   │   ├── IFilesVectorService.java       # 服务接口
│   │   └── impl/
│   │       └── FilesVectorServiceImpl.java # 服务实现
│   └── utils/
│       └── FileUtil.java                  # 文件处理工具类
├── src/main/resources/
│   ├── mapper/knowledge/
│   │   └── FilesVectorMapper.xml          # MyBatis SQL映射
│   └── sql/
│       ├── knowledge.sql                  # 原始数据库脚本
│       └── files_vector_enhanced.sql      # 增强版数据库脚本
└── README_Backend.md                      # 本文档
```

## 🎯 主要功能

### 1. 文件管理API

#### 基础CRUD操作
- `GET /knowledge/files/list` - 获取文件列表（支持分页和搜索）
- `GET /knowledge/files/{id}` - 获取文件详情
- `POST /knowledge/files` - 新增文件
- `PUT /knowledge/files` - 更新文件
- `DELETE /knowledge/files/{ids}` - 删除文件（软删除）

#### 文件上传功能
- `POST /knowledge/files/upload` - 单文件上传
- `POST /knowledge/files/batch` - 批量文件上传（最多50个）

#### 高级功能
- `GET /knowledge/files/search` - 搜索文件（支持文件名、描述、内容搜索）
- `GET /knowledge/files/stats` - 获取文件统计信息
- `GET /knowledge/files/format/{fileFormat}` - 按格式获取文件
- `GET /knowledge/files/user` - 获取当前用户的文件
- `GET /knowledge/files/preview/{id}` - 文件预览

## 📊 数据库设计

### files_vector 表结构

| 字段名 | 类型 | 说明 | 约束 |
|--------|------|------|------|
| id | BIGINT | 主键ID | AUTO_INCREMENT |
| url | VARCHAR(512) | 文件URL | NOT NULL |
| name | VARCHAR(128) | 文件名称 | NOT NULL |
| FileFormat | VARCHAR(32) | 文件格式 | NULL |
| userId | BIGINT | 创建用户ID | NOT NULL |
| content | TEXT | 文件内容 | NULL |
| description | VARCHAR(500) | 文件描述 | NULL |
| createTime | DATETIME | 创建时间 | DEFAULT CURRENT_TIMESTAMP |
| editTime | DATETIME | 编辑时间 | DEFAULT CURRENT_TIMESTAMP |
| updateTime | DATETIME | 更新时间 | DEFAULT CURRENT_TIMESTAMP ON UPDATE |
| isDelete | TINYINT | 是否删除 | DEFAULT 0 |

### 索引设计
- `idx_name` - 文件名索引
- `idx_userId` - 用户ID索引
- `idx_fileFormat` - 文件格式索引
- `idx_createTime` - 创建时间索引
- `idx_isDelete` - 删除状态索引

## 🛠️ 核心组件

### 1. FilesVectorController
REST API控制器，提供完整的文件管理接口。

**主要特性：**
- 参数验证和错误处理
- 权限控制（使用@PreAuthorize）
- 操作日志记录
- 支持分页查询
- 批量操作支持

### 2. FileUtil 工具类
文件处理的核心工具类。

**主要功能：**
- 文件格式自动识别
- 文件大小格式化
- 文件名验证
- 默认内容生成
- 文本文件内容提取

**支持的文件格式：**
- **文档类型**: DOC, PDF, XLS
- **图片类型**: JPG
- **代码类型**: JAVA
- **Markdown**: MD
- **其他类型**: OTHER

### 3. FileUploadDto
文件上传的数据传输对象。

**验证规则：**
- 文件名：必填，最大128字符
- 文件URL：必填，最大512字符
- 文件描述：可选，最大500字符

### 4. FilesVectorService
业务逻辑层，提供文件管理的核心业务功能。

**主要方法：**
- `insertFilesVector()` - 单文件插入
- `batchInsertFilesVector()` - 批量文件插入
- `searchFilesVector()` - 文件搜索
- `getFilesStats()` - 统计信息

## 🚀 使用示例

### 1. 单文件上传

```bash
POST /knowledge/files/upload
Content-Type: application/json

{
    "name": "示例文档.md",
    "url": "file://path/to/file.md",
    "fileFormat": "MD",
    "content": "# 标题\n\n这是示例内容",
    "description": "这是一个示例Markdown文档"
}
```

### 2. 批量文件上传

```bash
POST /knowledge/files/batch
Content-Type: application/json

[
    {
        "name": "文件1.md",
        "url": "file://path/to/file1.md",
        "content": "文件1内容"
    },
    {
        "name": "文件2.pdf",
        "url": "file://path/to/file2.pdf",
        "description": "PDF文档"
    }
]
```

### 3. 文件搜索

```bash
GET /knowledge/files/search?name=示例&fileFormat=MD
```

### 4. 获取统计信息

```bash
GET /knowledge/files/stats
```

返回格式：
```json
{
    "code": 200,
    "msg": "操作成功",
    "data": {
        "totalFiles": 15,
        "formatStats": [
            {
                "fileFormat": "MD",
                "fileCount": 8,
                "lastUploadTime": "2025-08-19 10:30:00"
            },
            {
                "fileFormat": "PDF",
                "fileCount": 4,
                "lastUploadTime": "2025-08-19 09:15:00"
            }
        ]
    }
}
```

## 🔐 权限配置

所有API都需要相应的权限：
- `knowledge:files:list` - 查看文件列表
- `knowledge:files:query` - 查看文件详情
- `knowledge:files:add` - 添加文件
- `knowledge:files:edit` - 编辑文件
- `knowledge:files:remove` - 删除文件
- `knowledge:files:export` - 导出文件

## 📝 注意事项

1. **文件大小限制**: 当前无硬编码限制，建议在网关层设置
2. **批量上传限制**: 单次最多50个文件
3. **软删除**: 删除操作为软删除，数据仍保留在数据库中
4. **用户隔离**: 每个用户只能操作自己的文件
5. **内容提取**: 仅文本文件支持内容自动提取

## 🔧 配置要求

1. **数据库**: MySQL 5.7+
2. **Java**: JDK 8+
3. **框架**: Spring Boot + MyBatis
4. **权限**: Spring Security

## 📋 部署清单

1. 执行SQL脚本创建表结构
2. 配置数据库连接
3. 配置权限系统
4. 启动应用服务
5. 测试API接口

## 🐛 故障排除

### 常见问题

1. **文件上传失败**
   - 检查文件名是否包含非法字符
   - 检查文件大小是否超限
   - 验证用户权限

2. **搜索结果为空**
   - 检查搜索条件是否正确
   - 确认数据库索引是否生效
   - 验证用户权限

3. **统计信息异常**
   - 检查数据库连接
   - 确认SQL查询语句
   - 验证数据完整性

## 📈 性能优化建议

1. **数据库优化**
   - 合理使用索引
   - 定期清理软删除数据
   - 考虑分表策略

2. **应用优化**
   - 使用缓存减少数据库查询
   - 批量操作优化
   - 异步处理大文件

3. **监控指标**
   - API响应时间
   - 数据库查询性能
   - 文件上传成功率
