-- 数据库连接和知识库表状态详细诊断
-- 在MySQL客户端中运行这些SQL命令

-- 1. 检查数据库连接
SELECT '数据库连接测试' AS 测试项目, VERSION() AS MySQL版本, NOW() AS 当前时间;

-- 2. 检查ry-vue数据库是否存在
SHOW DATABASES LIKE 'ry-vue';

-- 3. 切换到ry-vue数据库
USE ry_vue;

-- 4. 检查所有表
SELECT '所有表列表' AS 信息;
SHOW TABLES;

-- 5. 检查知识库相关表是否存在
SELECT '知识库相关表检查' AS 信息;
SHOW TABLES LIKE '%files%';
SHOW TABLES LIKE '%vector%';
SHOW TABLES LIKE 'files_vector';

-- 6. 如果表不存在，显示创建脚本
SELECT '表不存在，请运行 create-files-vector-table.sql 创建表' AS 提示
WHERE NOT EXISTS (SELECT 1 FROM information_schema.tables WHERE table_schema = 'ry_vue' AND table_name = 'files_vector');

-- 7. 如果表存在，查看表结构和数据
SELECT '表结构检查' AS 信息
WHERE EXISTS (SELECT 1 FROM information_schema.tables WHERE table_schema = 'ry_vue' AND table_name = 'files_vector');

DESCRIBE files_vector;

-- 8. 查看当前知识库文件数量
SELECT '当前知识库文件统计' AS 统计信息,
       COUNT(*) AS 总文件数,
       SUM(CASE WHEN is_delete = 0 OR is_delete IS NULL THEN 1 ELSE 0 END) AS 有效文件数,
       SUM(CASE WHEN is_delete = 1 THEN 1 ELSE 0 END) AS 已删除文件数
FROM files_vector;

-- 9. 查看最近的10个文件（包括已删除的）
SELECT id, name, url, file_format, user_id, create_time, update_time, is_delete
FROM files_vector
ORDER BY create_time DESC
LIMIT 10;

-- 10. 按文件格式统计
SELECT file_format, COUNT(*) as 数量
FROM files_vector
WHERE is_delete = 0 OR is_delete IS NULL
GROUP BY file_format
ORDER BY 数量 DESC;

-- 11. 检查表是否有数据但前端看不到的问题
SELECT '数据一致性检查' AS 信息;
SELECT COUNT(*) AS 表中记录数 FROM files_vector
WHERE (is_delete = 0 OR is_delete IS NULL)
  AND name IS NOT NULL
  AND name != '';

-- 12. 查看数据库连接状态
SELECT '数据库连接状态' AS 信息;
SHOW PROCESSLIST;
