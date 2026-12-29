<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="80px">
      <el-form-item label="操作人" prop="operName">
        <el-select
          v-model="queryParams.operName"
          filterable
          remote
          clearable
          placeholder="请输入姓名搜索"
          :remote-method="remoteSearchUser"
          :loading="userLoading"
          style="width: 260px"
        >
          <el-option v-for="u in userOptions" :key="u.userId" :label="u.nickName || u.userName" :value="u.nickName || u.userName"/>
        </el-select>
      </el-form-item>
      <el-form-item label="操作时间">
        <el-date-picker
          v-model="dateRange"
          type="datetimerange"
          range-separator="-"
          start-placeholder="开始时间"
          end-placeholder="结束时间"
          value-format="yyyy-MM-dd HH:mm:ss"
          :default-time="['00:00:00', '23:59:59']"
          style="width: 360px"/>
      </el-form-item>
      <el-form-item label="操作类型" prop="businessType">
        <el-select v-model="queryParams.businessType" clearable placeholder="请选择类型" style="width: 220px">
          <el-option v-for="d in dict.type.sys_oper_type" :key="d.value" :label="d.label" :value="d.value"/>
        </el-select>
      </el-form-item>
      <el-form-item label="操作结果" prop="status">
        <el-radio-group v-model="queryParams.status">
          <el-radio :label="undefined">全部</el-radio>
          <el-radio label="1">成功</el-radio>
          <el-radio label="0">失败</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
        <el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport" v-hasPermi="['auditlog:export']">导出</el-button>
        <el-button icon="el-icon-refresh-right" size="mini" @click="getList">刷新</el-button>
        <span style="margin-left: 12px">自动刷新</span>
        <el-switch v-model="autoRefresh" @change="onAutoRefreshChange"/>
        <el-checkbox v-model="includeLogin" style="margin-left: 16px" @change="handleQuery">含管理员登录</el-checkbox>
        <span style="margin-left: 12px"></span>
        <el-button-group style="margin-left: 200px;">
          <el-button
            :type="showStatistics ? '' : 'primary'"
            :plain="showStatistics"
            size="mini"
            icon="el-icon-s-grid"
            @click="setView('list')"
          >列表视图</el-button>
          <el-button
            :type="showStatistics ? 'primary' : ''"
            :plain="!showStatistics"
            size="mini"
            icon="el-icon-picture-outline"
            @click="setView('card')"
          >统计视图</el-button>
        </el-button-group>
      </el-form-item>
    </el-form>

    <!-- 统计视图 -->
    <div v-show="showStatistics" class="statistics-container">
      <el-row :gutter="20">
        <el-col :span="12">
          <el-card class="box-card">
            <div slot="header" class="clearfix">
              <span>操作类型 TOP5</span>
            </div>
            <div class="chart-container">
              <div ref="top5Chart" style="height: 300px;"></div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card class="box-card">
            <div slot="header" class="clearfix">
              <span>24小时操作趋势</span>
            </div>
            <div class="chart-container">
              <div ref="hourlyChart" style="height: 300px;"></div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 列表视图 -->
    <div v-show="!showStatistics">
      <el-table ref="tables" v-loading="loading" :data="list" :default-sort="defaultSort" @sort-change="handleSortChange">
        <el-table-column label="日志编号" align="center" prop="operId" width="120"/>
        <el-table-column label="系统模块" align="center" prop="title" :show-overflow-tooltip="true"/>
        <el-table-column label="操作类型" align="center" prop="businessType" width="110">
          <template slot-scope="scope">
            <dict-tag :options="dict.type.sys_oper_type" :value="scope.row.businessType"/>
          </template>
        </el-table-column>
        <el-table-column label="操作人员" align="center" prop="operName" width="120" sortable="custom" :sort-orders="['descending','ascending']"/>
        <el-table-column label="操作状态" align="center" prop="status" width="100">
          <template slot-scope="scope">
            <dict-tag :options="dict.type.sys_common_status" :value="scope.row.status"/>
          </template>
        </el-table-column>
        <el-table-column label="操作时间" align="center" prop="operTime" width="170" sortable="custom" :sort-orders="['descending','ascending']">
          <template slot-scope="scope">
            <span>{{ parseTime(scope.row.operTime) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作地址" align="center" prop="operIp" width="130" :show-overflow-tooltip="true"/>
        <el-table-column label="操作地点" align="center" prop="operLocation" :show-overflow-tooltip="true"/>
        <el-table-column label="操作" align="center" width="160">
          <template slot-scope="scope">
            <el-button type="text" size="small" @click="handleUpdate(scope.row)">修改</el-button>
            <el-button type="text" size="small" style="color: #ff4d4f" @click="handleDelete(scope.row.operId)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>



      <!-- 修改日志对话框 -->
        <el-dialog :title="'修改审计日志'" :visible.sync="updateDialogVisible" width="600px">
          <el-form ref="form" :model="form" :rules="rules" label-width="100px">
            <el-form-item label="操作人" prop="operName">
              <el-input v-model="form.operName"></el-input>
            </el-form-item>
            <el-form-item label="操作模块" prop="title">
              <el-input v-model="form.title"></el-input>
            </el-form-item>
            <el-form-item label="操作类型" prop="businessType">
              <el-select v-model="form.businessType" placeholder="请选择操作类型">
                <el-option v-for="d in dict.type.sys_oper_type" :key="d.value" :label="d.label" :value="d.value"></el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="操作状态" prop="status">
              <el-select v-model="form.status" placeholder="请选择状态">
                <el-option label="成功" value="0"></el-option>
                <el-option label="失败" value="1"></el-option>
              </el-select>
            </el-form-item>
          </el-form>
          <div slot="footer" class="dialog-footer">
            <el-button @click="updateDialogVisible = false">取消</el-button>
            <el-button type="primary" @click="submitUpdate">确定</el-button>
          </div>
        </el-dialog>

        <pagination
          v-show="total>0"
          :total="total"
          :page.sync="queryParams.pageNum"
          :limit.sync="queryParams.pageSize"
          @pagination="getList"
        />
    </div>
  </div>
</template>

<script>
import { list, exportExcel, deleteAuditLog, updateAuditLog } from '@/api/auditlog'
import { listUser } from '@/api/system/user'
import * as echarts from 'echarts'
import * as loginApi from '@/api/monitor/logininfor'

export default {
  name: 'AuditLog',
  dicts: ['sys_oper_type', 'sys_common_status'],
  data() {
    return {
      loading: false,
      list: [],
      total: 0,
      showSearch: true,
      dateRange: [],
      defaultSort: { prop: 'operTime', order: 'descending' },
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        operName: undefined,
        businessType: undefined,
        status: undefined
      },
      userOptions: [],
      userLoading: false,
      autoRefresh: false,
      refreshTimer: null,
      // 统计视图相关
      showStatistics: false,
      top5Chart: null,
      hourlyChart: null,
      statsLoading: false,
      // 是否包含管理员登录日志
      includeLogin: false,
      // 修改日志对话框
      updateDialogVisible: false,
      // 表单参数
      form: {},
      // 表单校验
      rules: {
          operName: [{ required: true, message: '操作人员不能为空', trigger: 'blur' }],
          title: [{ required: true, message: '操作模块不能为空', trigger: 'blur' }],
          businessType: [{ required: true, message: '操作类型不能为空', trigger: 'blur' }]
        }
    }
  },
  created() {
    this.initLast7Days()
    this.getList()
  },
  beforeDestroy() {
    this.clearTimer()
    if (this.top5Chart) this.top5Chart.dispose()
    if (this.hourlyChart) this.hourlyChart.dispose()
  },
  methods: {
    initLast7Days() {
      const end = new Date()
      const start = new Date()
      start.setDate(end.getDate() - 6)
      start.setHours(0,0,0,0)
      end.setHours(23,59,59,999)
      const fmt = d => this.parseTime(d, '{y}-{m}-{d} {h}:{i}:{s}')
      this.dateRange = [fmt(start), fmt(end)]
    },
    async getList() {
      this.loading = true
      try {
        // 操作日志
        const operRes = await list(this.addDateRange({ ...this.queryParams }, this.dateRange))
        let rows = operRes.rows || []
        let total = operRes.total || 0
        // 管理员登录（可选）
        if (this.includeLogin) {
          const loginQuery = { pageNum: this.queryParams.pageNum, pageSize: this.queryParams.pageSize }
          const loginRes = await loginApi.list(this.addDateRange(loginQuery, this.dateRange))
          const loginRows = (loginRes.rows || []).map(this.normalizeLoginRow)
          rows = rows.concat(loginRows)
          total = total + (loginRes.total || 0)
          // 合并后按时间倒序
          rows.sort((a, b) => new Date(b.operTime) - new Date(a.operTime))
        }
        this.list = rows
        this.total = total
      } finally {
        this.loading = false
      }
      if (this.showStatistics) {
        this.$nextTick(() => this.loadAllForStats())
      }
    },
    normalizeLoginRow(row) {
      // 判断是否为退出登录日志（根据消息内容区分）
      const isLogout = row.msg && (row.msg.includes('退出成功') || row.msg.includes('logout'));
      return {
        operId: `L${row.infoId || row.id || ''}`,
        title: isLogout ? '管理员退出' : '管理员登录',
        businessType: 0, // 归为"其他"，仅用于字典展示
        operName: row.userName,
        operIp: row.ipaddr,
        operLocation: row.loginLocation || row.location || '',
        status: row.status, // 0成功 1失败
        operTime: row.loginTime,
        costTime: undefined
      }
    },
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    resetQuery() {
      this.$refs.queryForm.resetFields()
      this.initLast7Days()
      this.queryParams.pageNum = 1
      this.getList()
    },
    handleSortChange(column) {
      this.queryParams.orderByColumn = column.prop
      this.queryParams.isAsc = column.order
      this.getList()
    },
    remoteSearchUser(query) {
      if (!query) { this.userOptions = []; return }
      this.userLoading = true
      listUser({ pageNum: 1, pageSize: 10, nickName: query, userName: query }).then(res => {
        this.userOptions = res.rows || []
        this.userLoading = false
      }).catch(() => { this.userLoading = false })
    },
    handleExport() {
      this.download('auditlog/export', { ...this.queryParams }, `auditlog_${new Date().getTime()}.xlsx`)
    },
    onAutoRefreshChange(val) {
      if (val) this.refreshTimer = setInterval(() => this.getList(), 5 * 60 * 1000)
      else this.clearTimer()
    },
    clearTimer() {
      if (this.refreshTimer) { clearInterval(this.refreshTimer); this.refreshTimer = null }
    },
    setView(mode) {
      if (mode === 'list') {
        this.showStatistics = false
      } else {
        this.showStatistics = true
        this.$nextTick(() => { this.initCharts(); this.loadAllForStats() })
      }
    },
    initCharts() {
      if (!this.top5Chart) this.top5Chart = echarts.init(this.$refs.top5Chart)
      if (!this.hourlyChart) this.hourlyChart = echarts.init(this.$refs.hourlyChart)
    },
    // 删除日志
    handleUpdate(row) {
      this.form = { ...row };
      this.updateDialogVisible = true;
    },
    handleDelete(operId) {
      this.$confirm('确定要删除这条日志吗？', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        deleteAuditLog(operId).then(response => {
          this.$message.success('删除成功');
          this.getList();
        });
      });
    },
    submitUpdate() {
      this.$refs.form.validate(valid => {
        if (valid) {
          updateAuditLog(this.form).then(response => {
            this.$message.success('修改成功');
            this.updateDialogVisible = false;
            this.getList();
          });
        }
      });
    },
    loadAllForStats() {
      const MAX_STATS_ROWS = 10000
      const statsQuery = { ...this.queryParams, pageNum: 1, pageSize: Math.min(this.total || MAX_STATS_ROWS, MAX_STATS_ROWS) }
      this.statsLoading = true
      Promise.all([
        list(this.addDateRange({ ...statsQuery }, this.dateRange)),
        this.includeLogin ? loginApi.list(this.addDateRange({ pageNum: 1, pageSize: statsQuery.pageSize }, this.dateRange)) : Promise.resolve({ rows: [] })
      ]).then(([operRes, loginRes]) => {
        const operRows = operRes.rows || []
        const loginRows = (loginRes.rows || []).map(this.normalizeLoginRow)
        const allRows = operRows.concat(loginRows).sort((a, b) => new Date(b.operTime) - new Date(a.operTime))
        this.updateCharts(allRows)
      }).finally(() => { this.statsLoading = false })
    },
    updateCharts(dataList) {
      if (!this.showStatistics) return
      this.updateTop5Chart(dataList)
      this.updateHourlyChart(dataList)
    },
    updateTop5Chart(dataList) {
      const typeCount = {}
      ;(dataList || []).forEach(item => {
        const typeLabel = this.selectDictLabel(this.dict.type.sys_oper_type, item.businessType) || '其他'
        typeCount[typeLabel] = (typeCount[typeLabel] || 0) + 1
      })
      const sortedTypes = Object.entries(typeCount).sort(([,a],[,b]) => b - a).slice(0,5)
      const option = { tooltip:{trigger:'axis',axisPointer:{type:'shadow'}}, grid:{left:'3%',right:'4%',bottom:'3%',containLabel:true}, xAxis:{type:'value'}, yAxis:{type:'category',data:sortedTypes.map(([t])=>t)}, series:[{name:'操作次数',type:'bar',data:sortedTypes.map(([,c])=>c),itemStyle:{color:'#409EFF'}}] }
      this.top5Chart.setOption(option)
    },
    updateHourlyChart(dataList) {
      const hourlyCount = new Array(24).fill(0)
      ;(dataList || []).forEach(item => { if (item.operTime){ const h=new Date(item.operTime).getHours(); if(!isNaN(h)) hourlyCount[h]++ } })
      const option = { tooltip:{trigger:'axis'}, grid:{left:'3%',right:'4%',bottom:'3%',containLabel:true}, xAxis:{type:'category',data:Array.from({length:24},(_,i)=>`${i}:00`)}, yAxis:{type:'value'}, series:[{name:'操作次数',type:'line',data:hourlyCount,smooth:true,itemStyle:{color:'#67C23A'},areaStyle:{color:{type:'linear',x:0,y:0,x2:0,y2:1,colorStops:[{offset:0,color:'rgba(103,194,58,0.3)'},{offset:1,color:'rgba(103,194,58,0.1)'}]}}}] }
      this.hourlyChart.setOption(option)
    }
  }
}
</script>

<style scoped>
.statistics-container { margin-bottom: 20px; }
.chart-container { padding: 10px; }
.box-card { margin-bottom: 20px; }
.box-card .el-card__header { padding: 15px 20px; border-bottom: 1px solid #EBEEF5; font-weight: bold; }
</style>


