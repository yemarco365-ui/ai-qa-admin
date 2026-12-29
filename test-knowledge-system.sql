-- 知识库系统完整诊断和测试脚本
-- 在MySQL客户端中运行这些SQL命令

-- 1. 检查数据库连接
SELECT '=== 数据库连接测试 ===' AS 测试项目, VERSION() AS MySQL版本, NOW() AS 当前时间;

-- 2. 检查ry-vue数据库是否存在
SHOW DATABASES LIKE 'ry-vue';

-- 3. 切换到ry-vue数据库
USE ry_vue;

-- 4. 检查files_vector表是否存在
SELECT '=== 表存在性检查 ===' AS 信息;
SHOW TABLES LIKE 'files_vector';

-- 5. 查看表结构
DESCRIBE files_vector;

-- 6. 查看当前数据统计
SELECT '=== 数据统计 ===' AS 信息;
SELECT
    COUNT(*) AS 总文件数,
    SUM(CASE WHEN isDelete = 0 OR isDelete IS NULL THEN 1 ELSE 0 END) AS 有效文件数,
    SUM(CASE WHEN isDelete = 1 THEN 1 ELSE 0 END) AS 已删除文件数,
    SUM(CASE WHEN isDelete IS NULL THEN 1 ELSE 0 END) AS 未标记文件数
FROM files_vector;

-- 7. 查看最近的5个文件
SELECT '=== 最近5个文件 ===' AS 信息;
SELECT id, name, FileFormat, userId, createTime, isDelete
FROM files_vector
ORDER BY createTime DESC
LIMIT 5;

-- 8. 按文件格式统计
SELECT '=== 文件格式统计 ===' AS 信息;
SELECT FileFormat, COUNT(*) as 数量
FROM files_vector
WHERE isDelete = 0 OR isDelete IS NULL
GROUP BY FileFormat
ORDER BY 数量 DESC;

-- 9. 检查数据完整性
SELECT '=== 数据完整性检查 ===' AS 信息;
SELECT
    COUNT(*) AS 总记录数,
    SUM(CASE WHEN name IS NULL OR name = '' THEN 1 ELSE 0 END) AS 空文件名,
    SUM(CASE WHEN url IS NULL OR url = '' THEN 1 ELSE 0 END) AS 空URL,
    SUM(CASE WHEN FileFormat IS NULL OR FileFormat = '' THEN 1 ELSE 0 END) AS 空格式
FROM files_vector;

-- 10. 测试软删除功能（如果需要测试删除）
-- 注意：取消注释下面的SQL来测试删除功能
-- SELECT '准备测试删除功能' AS 状态;
-- SELECT id, name FROM files_vector WHERE isDelete = 0 LIMIT 1;
-- UPDATE files_vector SET isDelete = 1 WHERE id = (SELECT MIN(id) FROM files_vector WHERE isDelete = 0);
-- SELECT '删除测试完成' AS 状态;

-- 11. 检查索引情况
SELECT '=== 索引检查 ===' AS 信息;
SHOW INDEX FROM files_vector;

-- 12. 数据库连接状态
SELECT '=== 数据库连接状态 ===' AS 信息;
SHOW PROCESSLIST;


