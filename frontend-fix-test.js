// 前端修复验证工具
// 在浏览器控制台中运行这些命令，验证修复效果

console.log('=== 前端修复验证 ===');

// 1. 检查Vue组件是否正常加载
console.log('检查Vue组件状态...');
if (window.Vue) {
    console.log('✅ Vue已加载');
} else {
    console.log('❌ Vue未加载');
}

// 2. 检查Element UI
if (window.ELEMENT) {
    console.log('✅ Element UI已加载');
} else {
    console.log('❌ Element UI未加载');
}

// 3. 检查上传功能
console.log('检查上传功能...');
const uploadElements = document.querySelectorAll('input[type="file"]');
console.log(`找到 ${uploadElements.length} 个文件输入元素`);

const elUploads = document.querySelectorAll('.el-upload');
console.log(`找到 ${elUploads.length} 个上传组件`);

// 4. 测试API调用
console.log('测试API调用...');
const token = localStorage.getItem('Admin-Token');

if (token) {
    console.log('✅ Token存在');

    // 测试获取文件列表
    fetch('/dev-api/knowledge/files/list?pageNum=1&pageSize=10', {
        method: 'GET',
        headers: {
            'Authorization': 'Bearer ' + token,
            'Content-Type': 'application/json'
        }
    })
    .then(response => {
        console.log(`API响应状态: ${response.status}`);
        if (response.status === 200) {
            console.log('✅ API调用成功');
            return response.json();
        } else {
            console.log('❌ API调用失败');
            return null;
        }
    })
    .then(data => {
        if (data) {
            console.log('✅ API返回数据:', {
                code: data.code,
                msg: data.msg,
                hasRows: !!data.rows,
                rowsCount: data.rows ? data.rows.length : 0,
                hasTotal: !!data.total,
                totalCount: data.total || 0
            });

            if (data.rows && data.rows.length > 0) {
                console.log('✅ 数据库中有数据，前端能正常获取');
                console.log('第一条数据:', data.rows[0]);
            } else {
                console.log('ℹ️ 数据库中暂无数据或查询条件过滤了所有数据');
            }
        }
    })
    .catch(error => {
        console.error('❌ API调用异常:', error);
    });
} else {
    console.log('❌ Token不存在');
}

// 5. 检查页面元素
console.log('检查页面元素...');
const tableElements = document.querySelectorAll('table, .el-table');
console.log(`找到 ${tableElements.length} 个表格元素`);

const paginationElements = document.querySelectorAll('.el-pagination');
console.log(`找到 ${paginationElements.length} 个分页元素`);

// 6. 总结
console.log('=== 修复效果总结 ===');
console.log('如果看到以下结果，说明修复成功：');
console.log('- ✅ Vue和Element UI正常加载');
console.log('- ✅ API调用返回200状态码');
console.log('- ✅ 能获取到rows和total字段');
console.log('- ✅ 前端表格和分页组件存在');
console.log('');
console.log('如果仍有问题，请检查：');
console.log('1. 后端服务是否正常启动');
console.log('2. 数据库连接是否正常');
console.log('3. 权限检查是否已临时移除');

// 使用方法：
// 1. 打开知识库管理页面
// 2. 按F12打开开发者工具
// 3. 在Console中运行此脚本
// 4. 查看输出结果
