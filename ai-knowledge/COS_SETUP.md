# 腾讯云COS配置说明

## 概述
本项目已集成腾讯云对象存储（COS）功能，支持文件上传到云端存储。

## 配置信息
当前配置的腾讯云COS信息：
- **Secret ID**: `<YOUR_COS_SECRET_ID>`
- **Secret Key**: `<YOUR_COS_SECRET_KEY>`
- **地域**: ap-shanghai
- **存储桶**: picture-1332806968
- **域名**: https://picture-1332806968.cos.ap-shanghai.myqcloud.com

## 功能特性
✅ **完整功能已启用**
- 文件上传到腾讯云COS
- 自动生成唯一文件名
- 支持文件删除（云端联动）
- 支持文件编辑和替换（云端联动）
- 自动清理临时文件
- 完整的错误处理

## 云端联动功能

### 1. 文件删除 - 云端联动
当删除知识库中的文件时：
- 从数据库中删除文件记录
- 自动从腾讯云COS中删除对应的云端文件
- 支持批量删除，每个文件都会同步删除云端文件

### 2. 文件编辑 - 云端联动
当编辑文件时：
- 如果用户上传了新文件，会自动替换云端文件
- 删除旧的云端文件
- 上传新文件到腾讯云COS
- 更新数据库记录

### 3. 文件替换 - 云端联动
在编辑模式下：
- 显示当前文件信息
- 支持文件替换功能
- 新文件上传到腾讯云COS
- 旧文件自动删除
- 支持文件下载功能

## 依赖配置
项目使用 `com.qcloud:cos_api:5.6.227` 依赖，已正确配置在 `ai-knowledge/pom.xml` 中。

## 使用方法

### 1. 前端上传
前端通过 `uploadFileToCos` API 上传文件：
```javascript
const formData = new FormData();
formData.append('file', file);
formData.append('fileName', fileName);
const response = await uploadFileToCos(formData);
```

### 2. 后端处理
后端 `CosManager` 类处理文件上传：
- 自动生成唯一文件名
- 上传到腾讯云COS
- 返回可访问的URL

### 3. 文件存储路径
文件存储在腾讯云COS的 `knowledge/` 目录下，格式为：
```
knowledge/{UUID}_{原始文件名}
```

## 配置位置
主要配置位于 `ai-admin/src/main/resources/application.yml`：
```yaml
tencent:
  cos:
    secret-id: ${COS_SECRET_ID:your-secret-id}
    secret-key: ${COS_SECRET_KEY:your-secret-key}
    region: ${COS_REGION:ap-shanghai}
    bucket-name: ${COS_BUCKET_NAME:picture-1332806968}
    domain: ${COS_DOMAIN:https://picture-1332806968.cos.ap-shanghai.myqcloud.com}
```

## 环境变量配置（可选）
如果需要使用环境变量覆盖配置，可以设置：
- `COS_SECRET_ID`: 腾讯云API密钥ID
- `COS_SECRET_KEY`: 腾讯云API密钥Key
- `COS_REGION`: 存储桶地域
- `COS_BUCKET_NAME`: 存储桶名称
- `COS_DOMAIN`: 自定义域名（可选）

### Windows
```cmd
set COS_SECRET_ID=your-secret-id
set COS_SECRET_KEY=your-secret-key
set COS_REGION=ap-shanghai
set COS_BUCKET_NAME=your-bucket-name
```

### Linux/Mac
```bash
export COS_SECRET_ID=your-secret-id
export COS_SECRET_KEY=your-secret-key
export COS_REGION=ap-shanghai
export COS_BUCKET_NAME=your-bucket-name
```

### IDE配置
在IDE的运行配置中添加环境变量。

## 快速测试
1. 启动应用
2. 访问知识库管理页面
3. 点击"上传文件"按钮
4. 选择文件上传
5. 检查文件是否成功上传到腾讯云COS

## 注意事项
- 文件上传大小限制：100MB
- 支持的文件格式：所有格式
- 上传的文件会自动生成唯一名称，避免冲突
- 临时文件会自动清理

## 故障排除
如果遇到问题：
1. 检查腾讯云COS配置是否正确
2. 确认网络连接正常
3. 查看应用日志中的错误信息
4. 验证存储桶权限设置

如果遇到问题，请联系开发团队或查看腾讯云COS官方文档。
