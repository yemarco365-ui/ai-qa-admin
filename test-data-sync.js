// 测试数据同步修复效果
// 在浏览器控制台中运行这些命令

console.log('=== 测试数据同步修复 ===');

// 1. 检查认证状态
const token = localStorage.getItem('Admin-Token');
console.log('Token状态:', token ? '✅ 有token' : '❌ 无token');

// 2. 测试API调用
if (token) {
    console.log('开始测试API调用...');

    // 测试获取文件列表
    fetch('/dev-api/knowledge/files/list?pageNum=1&pageSize=10', {
        method: 'GET',
        headers: {
            'Authorization': 'Bearer ' + token,
            'Content-Type': 'application/json'
        }
    })
    .then(response => {
        console.log('✅ API响应状态:', response.status);
        return response.json();
    })
    .then(data => {
        console.log('✅ API响应数据:', data);

        if (data.code === 200) {
            console.log('✅ API调用成功');
            console.log('📊 数据统计:', {
                总记录数: data.total || 0,
                返回记录数: data.rows ? data.rows.length : 0,
                响应消息: data.msg
            });

            if (data.rows && data.rows.length > 0) {
                console.log('✅ 成功获取到数据!');
                console.log('📝 第一条数据:', {
                    id: data.rows[0].id,
                    name: data.rows[0].name,
                    fileFormat: data.rows[0].fileFormat,
                    userId: data.rows[0].userId,
                    createTime: data.rows[0].createTime
                });

                // 检查是否包含数据库中的文件
                const dbFileNames = ['企业智能问答助手 - 产品方案.md', '企业智能问答助手 - 5G .md', '企业智能问答助手 - AI .md', '企业智能问答助 - 云计算.md'];
                const foundFiles = data.rows.filter(row => dbFileNames.includes(row.name));

                console.log('🔍 数据库文件匹配结果:', {
                    数据库中的文件数: dbFileNames.length,
                    API返回的文件数: foundFiles.length,
                    匹配的文件: foundFiles.map(f => f.name)
                });

                if (foundFiles.length === dbFileNames.length) {
                    console.log('🎉 数据同步修复成功！数据库中的所有文件都能在前端显示了！');
                } else {
                    console.log('⚠️ 数据同步部分成功，还有一些文件没有显示');
                }
            } else {
                console.log('❌ API返回了成功响应，但没有数据');
            }
        } else {
            console.log('❌ API调用失败:', data);
        }
    })
    .catch(error => {
        console.error('❌ API调用异常:', error);
    });
} else {
    console.log('❌ 没有有效的认证token，请先登录系统');
}

// 3. 总结
setTimeout(() => {
    console.log('\n=== 修复总结 ===');
    console.log('如果看到以下结果，说明修复成功：');
    console.log('- ✅ API响应状态为200');
    console.log('- ✅ 能获取到数据库中的4个文件');
    console.log('- ✅ 数据在前端正确显示');
    console.log('- ✅ 文件名与数据库一致');
    console.log('');
    console.log('如果仍有问题，请检查：');
    console.log('1. 后端服务是否重启');
    console.log('2. 数据库连接是否正常');
    console.log('3. SQL日志输出');
}, 2000);

// 使用方法：
// 1. 打开知识库管理页面
// 2. 按F12打开开发者工具
// 3. 在Console中复制粘贴此脚本
// 4. 查看测试结果
