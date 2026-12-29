@echo off
echo 运行数据库诊断...

mysql -h localhost -P 3306 -u root -p1234 ry_vue -e "
-- 检查表是否存在
SHOW TABLES LIKE 'files_vector';

-- 查看表结构
DESCRIBE files_vector;

-- 统计数据
SELECT '数据统计' AS info;
SELECT
    COUNT(*) AS total_records,
    SUM(CASE WHEN isDelete = 0 OR isDelete IS NULL THEN 1 ELSE 0 END) AS valid_records,
    SUM(CASE WHEN isDelete = 1 THEN 1 ELSE 0 END) AS deleted_records
FROM files_vector;

-- 查看所有数据
SELECT '所有数据' AS info;
SELECT id, name, FileFormat, userId, createTime, isDelete
FROM files_vector
ORDER BY createTime DESC;
"

echo.
echo 诊断完成！
pause
