// 快速检查当前状态
// 在浏览器控制台中运行

console.log('=== 快速状态检查 ===');

// 1. 检查token
const token = localStorage.getItem('Admin-Token');
console.log('Token:', token ? '✅ 存在' : '❌ 不存在');

// 2. 快速API测试
if (token) {
    fetch('/dev-api/knowledge/files/list?pageNum=1&pageSize=100', {
        headers: {'Authorization': 'Bearer ' + token}
    })
    .then(r => r.json())
    .then(data => {
        console.log('API结果:', {
            状态: data.code === 200 ? '✅ 成功' : '❌ 失败',
            总记录数: data.total || 0,
            返回记录数: data.rows ? data.rows.length : 0,
            文件列表: data.rows ? data.rows.map(r => r.name) : []
        });

        if (data.rows && data.rows.length > 0) {
            console.log('✅ 成功获取到数据！');
        } else {
            console.log('❌ API返回成功但无数据');
        }
    })
    .catch(e => console.error('❌ API错误:', e));
} else {
    console.log('❌ 请先登录系统');
}
