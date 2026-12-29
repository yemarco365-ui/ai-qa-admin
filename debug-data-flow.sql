-- 数据流调试脚本：检查从数据库到前端的完整数据流

-- 1. 连接测试
SELECT '=== 数据库连接测试 ===' AS 状态;
SELECT VERSION() AS MySQL版本, NOW() AS 当前时间;

-- 2. 检查files_vector表状态
SELECT '=== 表状态检查 ===' AS 状态;
SHOW TABLES LIKE 'files_vector';

-- 3. 查看表结构
DESCRIBE files_vector;

-- 4. 统计数据
SELECT '=== 数据统计 ===' AS 状态;
SELECT
    COUNT(*) AS 总记录数,
    SUM(CASE WHEN isDelete = 0 OR isDelete IS NULL THEN 1 ELSE 0 END) AS 有效记录数,
    SUM(CASE WHEN isDelete = 1 THEN 1 ELSE 0 END) AS 已删除记录数
FROM files_vector;

-- 5. 查看所有有效数据（用于前端显示的）
SELECT '=== 前端应该看到的数据 ===' AS 状态;
SELECT
    id,
    name,
    FileFormat,
    userId,
    content,
    description,
    createTime,
    updateTime,
    isDelete
FROM files_vector
WHERE (isDelete = 0 OR isDelete IS NULL)
  AND name IS NOT NULL
  AND name != ''
ORDER BY createTime DESC
LIMIT 20;

-- 6. 检查可能的问题数据
SELECT '=== 问题数据检查 ===' AS 状态;
SELECT
    COUNT(*) AS 空文件名记录数
FROM files_vector
WHERE name IS NULL OR name = '';

SELECT
    COUNT(*) AS 标记删除记录数
FROM files_vector
WHERE isDelete = 1;

-- 7. 模拟后端查询（不使用分页）
SELECT '=== 模拟后端查询结果 ===' AS 状态;
SELECT
    COUNT(*) AS 查询到的记录数
FROM files_vector
WHERE (isDelete = 0 OR isDelete IS NULL);

-- 8. 检查索引
SELECT '=== 索引状态 ===' AS 状态;
SHOW INDEX FROM files_vector;

-- 9. 数据库连接状态
SELECT '=== 数据库状态 ===' AS 状态;
SHOW PROCESSLIST;


