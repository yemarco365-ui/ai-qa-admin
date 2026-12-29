// 简单删除测试
// 在浏览器控制台中运行

console.log('=== 简单删除测试 ===');

const token = localStorage.getItem('Admin-Token');
if (!token) {
    console.log('❌ 请先登录系统');
    return;
}

// 测试删除文件ID为45的记录
const fileId = 45; // 企业智能问答助 - 云计算.md

console.log(`准备删除文件ID: ${fileId}`);

fetch(`/dev-api/knowledge/files/${fileId}`, {
    method: 'DELETE',
    headers: {
        'Authorization': 'Bearer ' + token,
        'Content-Type': 'application/json'
    }
})
.then(response => {
    console.log('删除请求状态:', response.status);
    return response.json();
})
.then(data => {
    console.log('删除结果:', data);

    if (data.code === 200) {
        console.log('✅ 删除操作成功');

        // 2秒后验证
        setTimeout(() => {
            console.log('验证删除结果...');
            fetch('/dev-api/knowledge/files/list?pageNum=1&pageSize=10', {
                headers: {'Authorization': 'Bearer ' + token}
            })
            .then(r => r.json())
            .then(result => {
                console.log('删除后剩余文件:', result.rows ? result.rows.length : 0);
                console.log('文件列表:', result.rows ? result.rows.map(f => f.name) : []);
            });
        }, 2000);
    } else {
        console.log('❌ 删除操作失败');
    }
})
.catch(error => {
    console.error('❌ 删除请求失败:', error);
});
