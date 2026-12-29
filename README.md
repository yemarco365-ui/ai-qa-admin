# 企业智能问答后台管理系统（AI QA Admin）

> 中国大学生服务外包创新创业大赛作品（校级三等奖）—— 后台管理端  
> 基于 **RuoYi-Vue** 二次开发，面向企业智能客服场景，提供知识库文档管理、对话历史审计、商户用户管理与扩展运营能力。

## 项目简介

本系统是企业智能问答平台的后台运维与管理中心，采用前后端分离架构：
- **后端**：Java + Spring Boot + MyBatis + Spring Security + JWT + MySQL + Redis
- **前端**：Vue 2 + Element UI + ECharts + Axios
- **对象存储**：腾讯云 COS（用于知识库文档的上传、替换与同步清理）

## 核心功能模块

### 1. 知识库文档管理（`ai-knowledge`）
- 支持单文件与批量文档上传（最多 50 个），自动识别文件格式并提取文本内容。
- 集成 **腾讯云 COS** 对象存储，打通「上传 → 编辑替换 → 逻辑删除 → 云端文件同步清理」全闭环。
- 提供按文件名 / 描述 / 内容检索、格式筛选、文件预览与统计分析接口。

### 2. 对话历史与审计（`ai-chathistory` & `ai-auditlog`）
- 支持按消息内容、消息类型（`user` / `ai`）、会话 ID、用户与时间范围多条件分页检索。
- 支持按会话 ID 回溯完整对话流程，并提供 Excel 导出功能。
- 结合 RBAC 细粒度权限控制完善操作审计日志记录与查询。

### 3. 商户管理与扩展能力（`ai-merchant` & `ai-extensions`）
- 提供商户用户管理接口与后台视图。
- 内置特性开关（Feature Flag）、Webhook、小组件（Widget）与工具配置扩展模块。

### 4. 数据看板与基础权限（基于若依 RBAC）
- 基于 ECharts 构建运营与知识库数据统计看板。
- 完整的用户、角色、菜单、部门、字典、参数、定时任务、服务监控与缓存监控能力。

## 目录结构

```text
.
├── ai-admin/         # 启动入口、Web 控制器、全局配置与审计日志桥接
├── ai-common/        # 通用工具类、异常与基础响应封装
├── ai-framework/     # Spring Security、JWT、拦截器与核心框架配置
├── ai-system/        # 系统权限、用户、角色、菜单等基础模块
├── ai-quartz/        # 定时任务调度模块
├── ai-generator/     # 代码生成器模块
├── ai-knowledge/     # 知识库文档管理与腾讯云 COS 集成
├── ai-chathistory/   # 对话历史管理、会话回溯与导出
├── ai-auditlog/      # 操作审计日志模块
├── ai-merchant/      # 商户用户管理模块
├── ai-extensions/    # Feature Flag / Webhook / Widget / Tool 扩展模块
├── ai-ui/            # Vue 2 + Element UI 后台管理前端
└── sql/              # 数据库初始化脚本
```

## 快速开始

### 环境要求
- JDK 8 / 11+
- Maven 3.6+
- MySQL 5.7 / 8.0
- Redis 5.0+
- Node.js 14 / 16（前端 `ai-ui`）

### 1. 初始化数据库
在 MySQL 中创建数据库 `ry-vue`，并按需导入 `sql/ry_20250522.sql`、`sql/quartz.sql` 以及 `create-files-vector-table.sql` 等业务脚本。

### 2. 配置环境变量与后端
修改 `ai-admin/src/main/resources/application-druid.yml` 中的数据库连接信息，并在系统环境变量中配置（已做脱敏处理）：

```bash
COS_SECRET_ID=<你的腾讯云 SecretId>
COS_SECRET_KEY=<你的腾讯云 SecretKey>
SEARCH_API_KEY=<你的搜索 API Key>
```

启动后端服务：`ai-admin` 模块中的主启动类。

### 3. 启动前端
```bash
cd ai-ui
npm install
npm run dev
```

## 致谢与说明
本项目后台基础框架基于开源项目 [RuoYi-Vue](https://gitee.com/y_project/RuoYi-Vue) 进行二次开发，在此感谢若依开源团队。仓库中敏感密钥已替换为环境变量占位符，仅用于项目展示与学习交流。
