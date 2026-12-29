@echo off
echo 数据库连接测试脚本
echo ===================

echo 请确保MySQL服务正在运行...
echo.

echo 连接数据库并运行测试...
mysql -h localhost -P 3306 -u root -p1234 ry_vue < test-db-connection.sql

echo.
echo 测试完成！
echo 请检查上面的输出结果。
echo 如果连接失败，请检查：
echo 1. MySQL服务是否启动
echo 2. 数据库连接参数是否正确
echo 3. 防火墙是否阻止了3306端口

pause


