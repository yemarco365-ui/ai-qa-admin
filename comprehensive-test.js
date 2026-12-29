// 全面测试脚本：诊断知识库数据同步问题
// 在浏览器控制台中运行这些命令

console.log('=== 知识库数据同步综合诊断 ===');

// 1. 检查认证状态
const token = localStorage.getItem('Admin-Token');
console.log('🔐 认证状态:', token ? '✅ 已登录' : '❌ 未登录');

// 2. 如果有token，测试各种API调用
if (token) {
    console.log('\n📡 开始API测试...');

    // 测试1: 获取第一页数据
    console.log('1️⃣ 测试第一页数据...');
    fetch('/dev-api/knowledge/files/list?pageNum=1&pageSize=10', {
        method: 'GET',
        headers: {
            'Authorization': 'Bearer ' + token,
            'Content-Type': 'application/json'
        }
    })
    .then(response => response.json())
    .then(data => {
        console.log('   第一页结果:', {
            状态: data.code === 200 ? '✅ 成功' : '❌ 失败',
            总记录数: data.total || 0,
            返回记录数: data.rows ? data.rows.length : 0,
            记录详情: data.rows ? data.rows.map(r => ({id: r.id, name: r.name})) : []
        });
    })
    .catch(error => console.error('   第一页请求失败:', error));

    // 测试2: 获取所有数据（大页码）
    setTimeout(() => {
        console.log('\n2️⃣ 测试大页码数据...');
        fetch('/dev-api/knowledge/files/list?pageNum=1&pageSize=100', {
            method: 'GET',
            headers: {
                'Authorization': 'Bearer ' + token,
                'Content-Type': 'application/json'
            }
        })
        .then(response => response.json())
        .then(data => {
            console.log('   大页码结果:', {
                状态: data.code === 200 ? '✅ 成功' : '❌ 失败',
                总记录数: data.total || 0,
                返回记录数: data.rows ? data.rows.length : 0,
                记录详情: data.rows ? data.rows.map(r => ({id: r.id, name: r.name, createTime: r.createTime})) : []
            });
        })
        .catch(error => console.error('   大页码请求失败:', error));
    }, 1000);

    // 测试3: 测试不同查询条件
    setTimeout(() => {
        console.log('\n3️⃣ 测试查询条件...');

        // 无条件查询
        fetch('/dev-api/knowledge/files/list', {
            method: 'GET',
            headers: {
                'Authorization': 'Bearer ' + token,
                'Content-Type': 'application/json'
            }
        })
        .then(response => response.json())
        .then(data => {
            console.log('   无条件查询结果:', {
                总记录数: data.total || 0,
                返回记录数: data.rows ? data.rows.length : 0
            });
        })
        .catch(error => console.error('   无条件查询失败:', error));

        // 按格式查询
        fetch('/dev-api/knowledge/files/list?fileFormat=MD', {
            method: 'GET',
            headers: {
                'Authorization': 'Bearer ' + token,
                'Content-Type': 'application/json'
            }
        })
        .then(response => response.json())
        .then(data => {
            console.log('   按格式查询结果:', {
                总记录数: data.total || 0,
                返回记录数: data.rows ? data.rows.length : 0
            });
        })
        .catch(error => console.error('   按格式查询失败:', error));
    }, 2000);

} else {
    console.log('\n❌ 无法测试API：没有有效的认证token');
    console.log('请先登录系统，然后重新运行此测试脚本');
}

// 3. 检查页面状态
setTimeout(() => {
    console.log('\n📱 检查页面状态...');

    // 检查表格元素
    const tables = document.querySelectorAll('table, .el-table');
    console.log('   表格元素数量:', tables.length);

    // 检查分页元素
    const paginations = document.querySelectorAll('.el-pagination');
    console.log('   分页元素数量:', paginations.length);

    // 检查文件列表相关的元素
    const fileItems = document.querySelectorAll('.el-table__row, .file-item');
    console.log('   文件列表项数量:', fileItems.length);

    console.log('\n🔍 诊断建议:');
    if (tables.length === 0) {
        console.log('   ⚠️ 没有找到表格元素，可能页面加载有问题');
    }
    if (paginations.length === 0) {
        console.log('   ⚠️ 没有找到分页元素，可能分页组件未加载');
    }
    if (fileItems.length === 0) {
        console.log('   ⚠️ 没有找到文件列表项，可能数据为空或显示有问题');
    }
}, 3000);

// 4. 最终总结
setTimeout(() => {
    console.log('\n📊 诊断总结');
    console.log('如果看到的问题：');
    console.log('1. API返回总记录数与数据库不符 → 数据库或查询有问题');
    console.log('2. API返回记录数为0但数据库有数据 → 查询条件或映射有问题');
    console.log('3. 前端表格为空但API有数据 → 前端渲染有问题');
    console.log('4. 分页不显示 → 分页组件配置问题');

    console.log('\n💡 解决方案建议：');
    console.log('1. 检查后端日志，看SQL查询是否正确');
    console.log('2. 验证数据库连接和表结构');
    console.log('3. 检查前端API调用参数');
    console.log('4. 验证分页组件的配置');
}, 4000);

// 使用方法：
// 1. 打开知识库管理页面
// 2. 按F12打开开发者工具
// 3. 在Console中复制粘贴此脚本
// 4. 等待所有测试完成（约5秒）
// 5. 查看诊断结果


