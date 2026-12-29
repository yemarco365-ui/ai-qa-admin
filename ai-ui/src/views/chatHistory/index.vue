<template>
  <div class="app-container">
    <!-- 顶部操作栏 -->
    <div class="top-operation-bar">
      <el-input
        v-model="queryParams.message"
        placeholder="请输入消息内容"
        clearable
        style="width: 200px; margin-right: 10px"
        @keyup.enter.native="handleQuery"
      />
      <el-button type="primary" icon="el-icon-search" @click="handleQuery">搜索</el-button>
      <el-button icon="el-icon-refresh" @click="resetQuery">重置</el-button>
      <el-button type="info" icon="el-icon-filter" @click="filterVisible = !filterVisible">筛选</el-button>
      <el-button
        type="danger"
        icon="el-icon-delete"
        :disabled="selectedRows.length === 0"
        @click="handleBatchDelete"
        style="margin-left: 10px"
      >
        批量删除 ({{ selectedRows.length }})
      </el-button>
    </div>

    <!-- 筛选面板 -->
    <div v-show="filterVisible" class="filter-panel">
      <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="filterVisible" size="small" label-width="80px">
        <el-form-item label="消息类型" prop="messageType">
          <el-select v-model="queryParams.messageType" placeholder="请选择消息类型" clearable style="width: 200px">
            <el-option label="用户消息" value="user"></el-option>
            <el-option label="AI消息" value="ai"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="会话ID" prop="appId">
          <el-input v-model="queryParams.appId" placeholder="请输入会话ID" clearable style="width: 200px"></el-input>
        </el-form-item>
        <el-form-item label="用户ID" prop="userId">
          <el-input v-model="queryParams.userId" placeholder="请输入用户ID" clearable style="width: 200px"></el-input>
        </el-form-item>
        <el-form-item label="时间范围" prop="dateRange">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="yyyy-MM-dd"
            @change="handleDateRangeChange"
            style="width: 240px"
          ></el-date-picker>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" @click="confirmFilter">确认筛选</el-button>
          <el-button icon="el-icon-refresh" @click="resetFilter">重置筛选</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 数据表格 -->
    <el-table
      v-loading="loading"
      :data="chatHistoryList"
      @selection-change="handleSelectionChange"
      style="width: 100%"
    >
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="消息内容" prop="message" min-width="300" show-overflow-tooltip>
        <template slot-scope="scope">
          <div class="message-preview">
            {{ scope.row.message }}
          </div>
        </template>
      </el-table-column>
      <el-table-column label="消息类型" align="center" width="100">
        <template slot-scope="scope">
          <el-tag :type="scope.row.messageType === 'user' ? 'primary' : 'success'">
            {{ scope.row.messageType === 'user' ? '用户' : 'AI' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="会话ID" prop="appId" align="center" width="100" />
      <el-table-column label="用户ID" prop="userId" align="center" width="100" />
      <el-table-column label="创建时间" align="center" prop="createTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.createTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="150">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-view" @click="handleDetail(scope.row)">查看</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <pagination
      v-show="total > 0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 详情对话框 -->
    <el-dialog title="对话详情" :visible.sync="detailDialogVisible" width="60%" class="chat-detail">
      <div v-if="detailData">
        <div class="message-item" v-for="(msg, index) in detailData" :key="index">
          <div class="message-header">
            <span class="message-type">
              <el-tag :type="msg.messageType === 'user' ? 'primary' : 'success'" size="small">
                {{ msg.messageType === 'user' ? '用户' : 'AI' }}
              </el-tag>
            </span>
            <span class="message-time">{{ parseTime(msg.createTime) }}</span>
          </div>
          <div class="message-content">{{ msg.message }}</div>
        </div>
      </div>
      <div slot="footer" class="text-right">
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listChatHistory, delChatHistory, batchDeleteChatHistory } from "@/api/chatHistory";
import Pagination from "@/components/Pagination";
import { resetForm } from "@/utils/ruoyi";

export default {
  name: "ChatHistory",
  components: { Pagination },
  data() {
    return {
      // 遮罩层
      loading: true,
      // 选中数组
      selectedRows: [],
      // 总条数
      total: 0,
      // 对话历史表格数据
      chatHistoryList: [],
      // 筛选面板显示状态
      filterVisible: false,
      // 详情对话框显示状态
      detailDialogVisible: false,
      // 详情数据
      detailData: [],
      // 日期范围
      dateRange: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        message: null,
        messageType: null,
        appId: null,
        userId: null,
        startTime: null,
        endTime: null
      }
    };
  },
  created() {
    this.getList();
  },
  methods: {
    /** 查询对话历史列表 */
    getList() {
      this.loading = true;
      listChatHistory(this.queryParams).then(response => {
        console.log('API响应:', response); // 调试信息
        console.log('响应类型:', typeof response); // 调试信息
        console.log('响应内容:', JSON.stringify(response)); // 调试信息
        
        // 直接使用response，不做严格验证
        if (response && response.data) {
          // 如果response有data属性
          this.chatHistoryList = response.data.rows || response.data || [];
          this.total = response.data.total || 0;
        } else if (response && response.rows) {
          // 如果response直接有rows属性
          this.chatHistoryList = response.rows;
          this.total = response.total || 0;
        } else {
          // 如果response就是数组
          this.chatHistoryList = Array.isArray(response) ? response : [];
          this.total = this.chatHistoryList.length;
        }
        
        console.log('处理后的数据:', this.chatHistoryList); // 调试信息
        console.log('总数:', this.total); // 调试信息
        this.loading = false;
      }).catch(error => {
        console.error('获取数据失败:', error); // 错误信息
        this.loading = false;
        this.$message.error('获取数据失败: ' + (error.message || '未知错误'));
        this.chatHistoryList = [];
        this.total = 0;
      });
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    /** 筛选按钮操作 */
    handleFilter() {
      this.filterVisible = !this.filterVisible;
    },
    /** 确认筛选 */
    confirmFilter() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    /** 重置筛选 */
    resetFilter() {
      this.dateRange = [];
      resetForm(this, "queryForm");
      this.queryParams = {
        pageNum: 1,
        pageSize: 10,
        message: null,
        messageType: null,
        appId: null,
        userId: null,
        startTime: null,
        endTime: null
      };
      this.getList();
    },
    /** 重置查询 */
    resetQuery() {
      this.dateRange = [];
      resetForm(this, "queryForm");
      this.handleQuery();
    },
    /** 日期范围变化处理 */
    handleDateRangeChange(val) {
      if (val) {
        this.queryParams.startTime = val[0];
        this.queryParams.endTime = val[1];
      } else {
        this.queryParams.startTime = null;
        this.queryParams.endTime = null;
      }
    },
    /** 多选框选中数据 */
    handleSelectionChange(selection) {
      this.selectedRows = selection;
    },
    /** 查看详情 */
    handleDetail(row) {
      // 这里可以根据会话ID查询完整的对话流程
      this.detailData = [row]; // 暂时只显示单条消息
      this.detailDialogVisible = true;
    },
    /** 关闭详情对话框 */
    handleDetailClose() {
      this.detailDialogVisible = false;
      this.detailData = [];
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const ids = row.id || this.selectedRows.map(item => item.id);
      this.$confirm('是否确认删除对话历史编号为"' + ids + '"的数据项?', "警告", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
      }).then(function() {
        return delChatHistory(ids);
      }).then(() => {
        this.getList();
        this.msgSuccess("删除成功");
      });
    },
    /** 批量删除 */
    handleBatchDelete() {
      if (this.selectedRows.length === 0) {
        this.$msgError("请选择要删除的数据");
        return;
      }
      const ids = this.selectedRows.map(item => item.id);
      this.$confirm('是否确认删除选中的对话历史数据?', "警告", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
      }).then(function() {
        return batchDeleteChatHistory(ids);
      }).then(() => {
        this.getList();
        this.$msgSuccess("删除成功");
      });
    }
  }
};
</script>

<style scoped>
.app-container {
  padding: 20px;
}

.top-operation-bar {
  margin-bottom: 20px;
  display: flex;
  align-items: center;
}

.filter-panel {
  background: #f5f7fa;
  padding: 20px;
  margin-bottom: 20px;
  border-radius: 4px;
}

.message-preview {
  max-width: 300px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.chat-detail .message-item {
  margin-bottom: 20px;
  padding: 15px;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
}

.chat-detail .message-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.chat-detail .message-time {
  color: #909399;
  font-size: 12px;
}

.chat-detail .message-content {
  line-height: 1.6;
  word-wrap: break-word;
}

.text-right {
  text-align: right;
}
</style>
