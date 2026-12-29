// 测试删除功能
// 在浏览器控制台中运行这些命令

console.log('=== 删除功能测试 ===');

// 1. 检查认证状态
const token = localStorage.getItem('Admin-Token');
console.log('Token状态:', token ? '✅ 存在' : '❌ 不存在');

// 2. 先获取当前数据状态
if (token) {
    console.log('\n1️⃣ 获取当前数据状态...');
    fetch('/dev-api/knowledge/files/list?pageNum=1&pageSize=100', {
        method: 'GET',
        headers: {
            'Authorization': 'Bearer ' + token,
            'Content-Type': 'application/json'
        }
    })
    .then(response => response.json())
    .then(data => {
        console.log('当前数据状态:', {
            总记录数: data.total || 0,
            返回记录数: data.rows ? data.rows.length : 0,
            文件列表: data.rows ? data.rows.map(r => ({id: r.id, name: r.name})) : []
        });

        // 如果有数据，测试删除功能
        if (data.rows && data.rows.length > 0) {
            console.log('\n2️⃣ 开始测试删除功能...');

            // 选择要删除的文件（取第一个文件作为测试）
            const fileToDelete = data.rows[0];
            console.log('选择要删除的文件:', {
                id: fileToDelete.id,
                name: fileToDelete.name
            });

            // 执行删除操作
            fetch(`/dev-api/knowledge/files/${fileToDelete.id}`, {
                method: 'DELETE',
                headers: {
                    'Authorization': 'Bearer ' + token,
                    'Content-Type': 'application/json'
                }
            })
            .then(deleteResponse => {
                console.log('删除请求状态:', deleteResponse.status);
                return deleteResponse.json();
            })
            .then(deleteResult => {
                console.log('删除操作结果:', deleteResult);

                if (deleteResult.code === 200) {
                    console.log('✅ 删除操作API调用成功');

                    // 等待一秒后重新查询
                    setTimeout(() => {
                        console.log('\n3️⃣ 验证删除结果...');
                        fetch('/dev-api/knowledge/files/list?pageNum=1&pageSize=100', {
                            method: 'GET',
                            headers: {
                                'Authorization': 'Bearer ' + token,
                                'Content-Type': 'application/json'
                            }
                        })
                        .then(response => response.json())
                        .then(newData => {
                            console.log('删除后的数据状态:', {
                                总记录数: newData.total || 0,
                                返回记录数: newData.rows ? newData.rows.length : 0,
                                文件列表: newData.rows ? newData.rows.map(r => ({id: r.id, name: r.name})) : []
                            });

                            // 检查删除的文件是否还在列表中
                            const deletedFileStillExists = newData.rows ?
                                newData.rows.some(r => r.id === fileToDelete.id) : false;

                            if (deletedFileStillExists) {
                                console.log('❌ 删除失败：文件仍然存在于列表中');
                                console.log('⚠️ 可能原因：');
                                console.log('   - 数据库删除操作未执行');
                                console.log('   - 缓存未清理');
                                console.log('   - 事务回滚');
                            } else {
                                console.log('✅ 删除成功：文件已从列表中移除');
                                console.log('📊 记录数变化:', (data.rows.length) + ' → ' + (newData.rows ? newData.rows.length : 0));
                            }
                        })
                        .catch(error => {
                            console.error('❌ 验证删除结果失败:', error);
                        });
                    }, 2000); // 等待2秒让删除操作完成

                } else {
                    console.log('❌ 删除操作API调用失败:', deleteResult);
                }
            })
            .catch(error => {
                console.error('❌ 删除请求失败:', error);
            });

        } else {
            console.log('ℹ️ 没有可删除的数据');
        }
    })
    .catch(error => {
        console.error('❌ 获取数据失败:', error);
    });
} else {
    console.log('❌ 请先登录系统');
}

// 使用方法：
// 1. 打开知识库管理页面
// 2. 按F12打开开发者工具
// 3. 在Console中复制粘贴此脚本
// 4. 观察删除操作的完整过程
// 5. 查看删除前后的数据变化
