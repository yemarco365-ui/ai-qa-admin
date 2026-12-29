// 前端调试工具：在浏览器控制台中运行这些命令

// 1. 检查认证状态
console.log('=== 认证状态检查 ===');
const token = localStorage.getItem('Admin-Token');
console.log('Token存在:', !!token);
console.log('Token长度:', token ? token.length : 0);
console.log('Token前50字符:', token ? token.substring(0, 50) + '...' : '无');

// 2. 测试不带认证的API调用
console.log('=== 无认证API调用测试 ===');
fetch('/dev-api/knowledge/files/list?pageNum=1&pageSize=10', {
    method: 'GET',
    headers: {
        'Content-Type': 'application/json'
    }
})
.then(response => {
    console.log('无认证响应状态:', response.status);
    console.log('无认证响应头:', Object.fromEntries(response.headers.entries()));
    return response.json();
})
.then(data => {
    console.log('无认证API响应:', data);
})
.catch(error => {
    console.error('无认证API调用失败:', error);
});

// 3. 测试带认证的API调用
console.log('=== 带认证API调用测试 ===');
if (token) {
    fetch('/dev-api/knowledge/files/list?pageNum=1&pageSize=10', {
        method: 'GET',
        headers: {
            'Authorization': 'Bearer ' + token,
            'Content-Type': 'application/json'
        }
    })
    .then(response => {
        console.log('带认证响应状态:', response.status);
        console.log('带认证响应头:', Object.fromEntries(response.headers.entries()));
        return response.json();
    })
    .then(data => {
        console.log('带认证API响应数据:', data);
        if (data.rows) {
            console.log('数据条数:', data.rows.length);
            console.log('总记录数:', data.total);
            if (data.rows.length > 0) {
                console.log('第一条数据:', data.rows[0]);
            }
        }
    })
    .catch(error => {
        console.error('带认证API调用失败:', error);
    });
} else {
    console.log('没有token，跳过带认证的测试');
}

// 4. 检查页面状态
console.log('=== 页面状态检查 ===');
if (typeof window !== 'undefined') {
    console.log('当前URL:', window.location.href);
    console.log('User-Agent:', navigator.userAgent);

    // 检查是否有Vue实例
    if (window.Vue) {
        console.log('Vue已加载');
    }

    // 检查Element UI
    if (window.ELEMENT) {
        console.log('Element UI已加载');
    }
}

// 5. 快速测试
console.log('=== 快速测试结果 ===');
console.log('认证状态:', token ? '✅ 有token' : '❌ 无token');
console.log('建议: 如果有token但API还是401，请检查token是否过期或格式是否正确');

// 使用说明：
// 1. 在浏览器中打开知识库管理页面
// 2. 按F12打开开发者工具
// 3. 切换到Console标签
// 4. 复制粘贴上面的代码并执行
// 5. 查看输出的调试信息
