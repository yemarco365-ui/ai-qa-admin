<template>
  <div class="app-container home">
    <!-- 欢迎横幅 -->
    <el-row :gutter="20" class="welcome-banner">
      <el-col :span="24">
        <div class="welcome-card">
          <div class="welcome-content">
            <h1 class="welcome-title">欢迎使用企业智助管理中枢</h1>

            <p class="welcome-subtitle">高效、安全、易用的企业级管理系统</p>
            <div class="welcome-time">{{ currentTime }}</div>
          </div>
          <div class="welcome-illustration">
            <i class="el-icon-s-home"></i>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 快捷操作 -->
    <el-row :gutter="20" class="quick-actions">
      <el-col :span="24">
        <el-card class="box-card">
          <div slot="header" class="clearfix">
            <span>快捷操作</span>
          </div>
          <div class="action-grid">
            <div class="action-item" @click="handleQuickAction('user')">
              <i class="el-icon-user-solid"></i>
              <span>人员管理</span>
            </div>
            <div class="action-item" @click="handleQuickAction('knowledge')">
              <i class="el-icon-document"></i>
              <span>知识库管理</span>
            </div>
            <div class="action-item" @click="handleQuickAction('chat')">
              <i class="el-icon-chat-line-round"></i>
              <span>问答系统管理</span>
            </div>

            <div class="action-item" @click="handleQuickAction('log')">
              <i class="el-icon-document"></i>
              <span>日志管理</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-section">
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card">
          <div class="stat-icon users">
            <i class="el-icon-user-solid"></i>
          </div>
          <div class="stat-content">
            <div class="stat-number">{{ stats.totalUsers }}</div>
            <div class="stat-label">总用户数</div>
            <div class="stat-subtext">今日新增: {{ stats.todayNewUsers }}</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card">
          <div class="stat-icon orders">
            <i class="el-icon-s-check"></i>
          </div>
          <div class="stat-content">
            <div class="stat-number">{{ stats.adminCount }}</div>
            <div class="stat-label">管理员数</div>
            <div class="stat-subtext" style="opacity: 0.7;">系统管理员账户</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card">
          <div class="stat-icon revenue">
            <i class="el-icon-document"></i>
          </div>
          <div class="stat-content">
            <div class="stat-number">{{ stats.totalFiles }}</div>
            <div class="stat-label">知识库文件总量</div>
            <div class="stat-subtext">今日新增: {{ stats.todayNewFiles }}</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card">
          <div class="stat-icon growth">
            <i class="el-icon-chat-line-round"></i>
          </div>
          <div class="stat-content">
            <div class="stat-number">{{ stats.totalMessages }}</div>
            <div class="stat-label">累计对话消息量</div>
            <div class="stat-subtext">用户: {{ stats.userMessages }} | AI: {{ stats.aiMessages }}</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 概览图表 -->
    <el-row :gutter="20" class="overview-charts">
      <el-col :xs="24" :md="12">
        <el-card class="box-card" shadow="hover">
          <div slot="header" class="clearfix">
            <span>用户数量趋势</span>
          </div>
          <line-chart :height="'280px'" :chart-data="userChartData" />
        </el-card>
      </el-col>
      <el-col :xs="24" :md="12">
        <el-card class="box-card" shadow="hover">
          <div slot="header" class="clearfix">
            <span>知识库文件数量趋势</span>
          </div>
          <line-chart :height="'280px'" :chart-data="fileChartData" />
        </el-card>
      </el-col>
    </el-row>

    <!-- 最新动态 -->
    <el-row :gutter="20" class="recent-updates">
      <el-col :span="24">
        <el-card class="box-card">
          <div slot="header" class="clearfix">
            <span>最新动态</span>
            <el-button style="float: right; padding: 3px 0" type="text" icon="el-icon-refresh" @click="refreshActivities"></el-button>
            <span v-if="isUpdating" style="float: right; margin-right: 10px; color: #409eff; font-size: 12px;">
              <i class="el-icon-loading"></i> 更新中...
            </span>
          </div>
          <div class="updates-list">
            <div v-for="(activity, index) in recentActivities" :key="index" class="update-item">
          <div class="update-icon">
            <i :class="getActivityIcon(activity.businessType)"></i>
          </div>
          <div class="update-content">
            <div class="update-text">{{ activity.operName }} - {{ activity.title }}</div>
            <div class="update-meta">
              <span class="update-time">{{ parseTime(activity.operTime) }}</span>
              <span class="update-user">IP: {{ activity.operIp }}</span>
            </div>
          </div>
          <div class="update-status" :class="getStatusClass(activity.status)">
            {{ activity.status === 0 ? '成功' : '失败' }}
          </div>
        </div>
            <div class="view-more" @click="viewMoreActivities">
              <i class="el-icon-arrow-down"></i>
              <span>查看更多动态...</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 系统信息 -->
    <el-row :gutter="20" class="system-info">
      <el-col :span="12">
        <el-card class="box-card">
          <div slot="header" class="clearfix">
            <span>系统信息</span>
            <el-button v-if="loading" style="float: right; padding: 3px 0" type="text" icon="el-icon-refresh" :loading="loading"></el-button>
          </div>
          <div class="info-list" v-loading="loading">
            <div class="info-item">
              <span class="info-label">服务器名称：</span>
              <span class="info-value">{{ serverInfo.sys ? serverInfo.sys.computerName : '加载中...' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">服务器IP：</span>
              <span class="info-value">{{ serverInfo.sys ? serverInfo.sys.computerIp : '加载中...' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">操作系统：</span>
              <span class="info-value">{{ serverInfo.sys ? serverInfo.sys.osName : '加载中...' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">系统架构：</span>
              <span class="info-value">{{ serverInfo.sys ? serverInfo.sys.osArch : '加载中...' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">Java版本：</span>
              <span class="info-value">{{ serverInfo.jvm ? serverInfo.jvm.version : '加载中...' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">项目路径：</span>
              <span class="info-value">{{ serverInfo.sys ? serverInfo.sys.userDir : '加载中...' }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="box-card">
          <div slot="header" class="clearfix">
            <span>系统监控</span>
            <el-button v-if="loading" style="float: right; padding: 3px 0" type="text" icon="el-icon-refresh" :loading="loading"></el-button>
          </div>
          <div class="monitor-list" v-loading="loading">
            <div class="monitor-item">
              <span class="monitor-label">CPU核心数：</span>
              <span class="monitor-value">{{ serverInfo.cpu ? serverInfo.cpu.cpuNum : '加载中...' }}</span>
            </div>
            <div class="monitor-item">
              <span class="monitor-label">CPU使用率：</span>
              <span class="monitor-value" :class="{'text-warning': serverInfo.cpu && serverInfo.cpu.used > 80, 'text-danger': serverInfo.cpu && serverInfo.cpu.used > 90}">
                {{ serverInfo.cpu ? serverInfo.cpu.used + '%' : '加载中...' }}
              </span>
            </div>
            <div class="monitor-item">
              <span class="monitor-label">内存总量：</span>
              <span class="monitor-value">{{ serverInfo.mem ? serverInfo.mem.total + ' GB' : '加载中...' }}</span>
            </div>
            <div class="monitor-item">
              <span class="monitor-label">内存使用率：</span>
              <span class="monitor-value" :class="{'text-warning': serverInfo.mem && serverInfo.mem.usage > 80, 'text-danger': serverInfo.mem && serverInfo.mem.usage > 90}">
                {{ serverInfo.mem ? serverInfo.mem.usage + '%' : '加载中...' }}
              </span>
            </div>
            <div class="monitor-item">
              <span class="monitor-label">JVM内存：</span>
              <span class="monitor-value">{{ serverInfo.jvm ? serverInfo.jvm.total + ' MB' : '加载中...' }}</span>
            </div>
            <div class="monitor-item">
              <span class="monitor-label">JVM使用率：</span>
              <span class="monitor-value" :class="{'text-warning': serverInfo.jvm && serverInfo.jvm.usage > 80, 'text-danger': serverInfo.jvm && serverInfo.jvm.usage > 90}">
                {{ serverInfo.jvm ? serverInfo.jvm.usage + '%' : '加载中...' }}
              </span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 知识库与问答系统信息（紧跟系统信息/系统监控下方） -->
    <el-row :gutter="20" class="system-info equal-cards" type="flex" align="stretch" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card class="box-card">
          <div slot="header" class="clearfix">
            <span>知识库信息</span>
          </div>
          <div class="info-list">
            <div class="info-item">
              <span class="info-label">文件总量：</span>
              <span class="info-value">{{ knowledgeInfo.totalFiles }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">今日新增文件：</span>
              <span class="info-value">{{ knowledgeInfo.todayNewFiles }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="box-card">
          <div slot="header" class="clearfix">
            <span>问答系统信息</span>
          </div>
          <div class="info-list">
            <div class="info-item">
              <span class="info-label">累计消息：</span>
              <span class="info-value">{{ qaInfo.totalMessages }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">用户消息：</span>
              <span class="info-value">{{ qaInfo.userMessages }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">AI消息：</span>
              <span class="info-value">{{ qaInfo.aiMessages }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">会话数量：</span>
              <span class="info-value">{{ qaInfo.sessionCount }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { getServer } from "@/api/monitor/server"
import { getDashboardStats } from "@/api/system/user"
import { list as listAuditLog } from "@/api/auditlog"
import { getFilesStats, getFilesDailyStats } from "@/api/knowledge/files"
import { getChatHistoryStats } from "@/api/chatHistory"
import { getMerchantUserStats, getMerchantUserDailyStats } from "@/api/merchant/user"
import { list as listOperLog, recentOperlog } from "@/api/monitor/operlog" // 导入操作日志API
import LineChart from '@/views/dashboard/LineChart'

export default {
  name: 'Index',
  components: { LineChart },
  data() {
    return {
      currentTime: '',
      timer: null,
      // 系统信息
      serverInfo: {},
      // 加载状态
      loading: true,
      // 统计信息
      stats: {
        totalUsers: 0,
        todayNewUsers: 0,
        adminCount: 0,
        totalFiles: 0,
        todayNewFiles: 0,
        totalMessages: 0,
        userMessages: 0,
        aiMessages: 0
      },
      // 概览图表数据
      userChartData: { labels: [], data: [], name: '用户数' },
      fileChartData: { labels: [], data: [], name: '文件数' },
      // 知识库与问答系统信息
      knowledgeInfo: {
        totalFiles: 0,
        todayNewFiles: 0
      },
      qaInfo: {
        totalMessages: 0,
        userMessages: 0,
        aiMessages: 0,
        sessionCount: 0
      },
      recentActivities: [
        { text: '用户张三登录系统', time: '2分钟前', type: 'login', user: '张三', status: '成功' },
        { text: '管理员更新了系统配置', time: '5分钟前', type: 'update', user: '管理员', status: '成功' },
        { text: '新增用户注册', time: '10分钟前', type: 'register', user: '系统', status: '成功' },
        { text: '系统备份完成', time: '1小时前', type: 'backup', user: '系统', status: '成功' },
        { text: '数据库优化完成', time: '2小时前', type: 'optimize', user: '系统', status: '成功' }
      ],
      activityTimer: null, // 新增动态更新定时器
      isUpdating: false // 动态更新状态
    }
  },
  mounted() {
      this.updateTime()
      this.timer = setInterval(this.updateTime, 1000)
      this.getServerInfo()
      this.getRecentAuditLogs()
      // 启动动态更新定时器
      this.activityTimer = setInterval(this.updateActivities, 30000) // 每30秒更新一次
    },
  beforeDestroy() {
    if (this.timer) {
      clearInterval(this.timer)
    }
    if (this.activityTimer) {
      clearInterval(this.activityTimer)
    }
  },
  methods: {
    getRecentAuditLogs() {
      // 调用放行的 recentOperlog 接口，直接保留原始字段结构
      recentOperlog(5).then(res => {
        const rows = Array.isArray(res?.data) ? res.data : (res?.data?.rows || [])
        this.recentActivities = rows
      }).catch(() => {})
    },
    // 获取服务器信息和统计数据
    getServerInfo() {
      this.loading = true

      // 同时获取服务器信息、总统计、知识库文件统计、对话历史统计、最新日志（容错）
      Promise.allSettled([
        getServer(),
        getDashboardStats(),
        getFilesStats(),
        getChatHistoryStats(),
        getMerchantUserStats(),
        getMerchantUserDailyStats(),
        getFilesDailyStats(),
        // 优先使用放行的recent接口；保留list接口在fallback中调用
        recentOperlog(5)
      ]).then((results) => {
        const [serverRes, statsRes, filesStatsRes, chatStatsRes, merchantStatsRes, userDailyRes, fileDailyRes, operLogRes] = results
        // 服务器信息
        if (serverRes.status === 'fulfilled' && serverRes.value && serverRes.value.data) {
          this.serverInfo = serverRes.value.data
        }
        // 更新统计信息（用户、管理员等）
        if (statsRes.status === 'fulfilled' && statsRes.value && statsRes.value.data) {
          this.updateStats(statsRes.value.data)
        }
        // 知识库文件统计
        if (filesStatsRes.status === 'fulfilled' && filesStatsRes.value && filesStatsRes.value.data) {
          const f = filesStatsRes.value.data
          this.stats.totalFiles = (typeof f.totalFiles === 'number') ? f.totalFiles : (f.totalFiles || 0)
          this.stats.todayNewFiles = (typeof f.todayNewFiles === 'number') ? f.todayNewFiles : (f.todayNewFiles || 0)
          // 知识库信息卡片
          this.knowledgeInfo.totalFiles = this.stats.totalFiles
          this.knowledgeInfo.todayNewFiles = this.stats.todayNewFiles
        }
        // 对话历史统计
        if (chatStatsRes.status === 'fulfilled' && chatStatsRes.value && chatStatsRes.value.data) {
          const c = chatStatsRes.value.data
          const totalMessages = (typeof c.totalMessages === 'number') ? c.totalMessages : (c.totalCount || 0)
          const userMessages = (typeof c.userMessages === 'number') ? c.userMessages : 0
          const aiMessages = (typeof c.aiMessages === 'number') ? c.aiMessages : 0

          this.stats.totalMessages = totalMessages
          this.stats.userMessages = userMessages
          this.stats.aiMessages = aiMessages
          // 问答系统信息卡片
          this.qaInfo.totalMessages = totalMessages
          this.qaInfo.userMessages = userMessages
          this.qaInfo.aiMessages = aiMessages
          this.qaInfo.sessionCount = (typeof c.sessionCount === 'number') ? c.sessionCount : 0
        }
        // 人员管理用户统计覆盖首页用户统计
        if (merchantStatsRes.status === 'fulfilled' && merchantStatsRes.value && merchantStatsRes.value.data) {
          const u = merchantStatsRes.value.data
          this.stats.totalUsers = (typeof u.totalUsers === 'number') ? u.totalUsers : (u.totalUsers || 0)
          this.stats.todayNewUsers = (typeof u.todayNewUsers === 'number') ? u.todayNewUsers : (u.todayNewUsers || 0)
        }

        // 使用每日统计更新图表
        const userDailyData = (userDailyRes.status === 'fulfilled') ? userDailyRes.value?.data : null
        const fileDailyData = (fileDailyRes.status === 'fulfilled') ? fileDailyRes.value?.data : null
        this.updateChartsDaily(userDailyData, fileDailyData)
        
        // 更新最新动态为真实日志数据（保持原始字段给模板使用）
        if (operLogRes.status === 'fulfilled' && operLogRes.value && operLogRes.value.data) {
          const rows = Array.isArray(operLogRes.value.data)
            ? operLogRes.value.data
            : (operLogRes.value.data.rows || [])
          this.recentActivities = rows
        }
        // 如果recent接口失败，降级调用list接口一次
        if (!(operLogRes.status === 'fulfilled') ) {
          listOperLog({ pageNum: 1, pageSize: 5, orderByColumn: 'oper_time', isAsc: 'desc' }).then(response => {
            if (response && response.data && Array.isArray(response.data.rows)) {
              this.recentActivities = response.data.rows
            }
          }).catch(() => {})
        }
        
        this.loading = false
      }).catch(() => {
        // allSettled理应不抛错，这里兜底
        this.loading = false
      })
    },
    // 更新统计信息
    updateStats(dashboardStats) {
      if (dashboardStats) {
        // 使用API返回的统计数据
        this.stats.totalUsers = dashboardStats.totalUsers || 0
        this.stats.todayNewUsers = dashboardStats.todayNewUsers || 0
        this.stats.adminCount = dashboardStats.adminCount || 0
        this.stats.totalFiles = dashboardStats.totalFiles || 0
        this.stats.todayNewFiles = dashboardStats.todayNewFiles || 0
        this.stats.totalMessages = dashboardStats.totalMessages || 0
        this.stats.userMessages = dashboardStats.userMessages || 0
        this.stats.aiMessages = dashboardStats.aiMessages || 0
      } else {
        // 备用：使用服务器信息
        if (this.serverInfo.cpu) {
          this.stats.totalUsers = this.serverInfo.cpu.cpuNum || 0
        }
        if (this.serverInfo.mem) {
          this.stats.adminCount = Math.round(this.serverInfo.mem.total) || 0
        }
        if (this.serverInfo.jvm) {
          this.stats.totalFiles = Math.round(this.serverInfo.jvm.total) || 0
        }
      }
    },
    // 使用每日统计更新图表
    updateChartsDaily(userDaily, fileDaily) {
      if (userDaily && userDaily.labels && Array.isArray(userDaily.totals)) {
        this.userChartData = {
          labels: userDaily.labels,
          data: userDaily.totals,
          name: '用户数',
          highlightIndex: userDaily.highlightIndex
        }
      }
      if (fileDaily && fileDaily.labels && Array.isArray(fileDaily.totals)) {
        this.fileChartData = {
          labels: fileDaily.labels,
          data: fileDaily.totals,
          name: '文件数',
          highlightIndex: fileDaily.highlightIndex
        }
      }
    },
    updateTime() {
      const now = new Date()
      const year = now.getFullYear()
      const month = String(now.getMonth() + 1).padStart(2, '0')
      const day = String(now.getDate()).padStart(2, '0')
      const hours = String(now.getHours()).padStart(2, '0')
      const minutes = String(now.getMinutes()).padStart(2, '0')
      const seconds = String(now.getSeconds()).padStart(2, '0')
      
      this.currentTime = `${year}年${month}月${day}日 ${hours}:${minutes}:${seconds}`
    },
    handleQuickAction(action) {
      switch (action) {
        case 'user':
          this.$router.push('/merchant/user')
          break
        case 'knowledge':
          this.$router.push('/knowledge/files')
          break
        case 'chat':
          this.$router.push('/chatHistory/chatHistory')
          break

        case 'log':
          this.$router.push('/auditlog/index')
          break
        default:
          this.$message.info('功能开发中...')
      }
    },
    updateActivities() {
      // 改为定时从后端拉取，移除本地模拟新增
      this.isUpdating = true
      recentOperlog(5).then(res => {
        const rows = Array.isArray(res?.data) ? res.data : (res?.data?.rows || [])
        this.recentActivities = rows
      }).finally(() => {
        this.isUpdating = false
      })
    },
    refreshActivities() {
      // 触发一次真实刷新
      this.updateActivities()
    },
    viewMoreActivities() {
      // 跳转到日志列表页面
      this.$router.push('/auditlog/index')
    },
    getActivityIcon(type) {
      switch (type) {
        case 'login':
          return 'el-icon-user-solid'
        case 'update':
          return 'el-icon-s-check'
        case 'register':
          return 'el-icon-user-solid'
        case 'backup':
          return 'el-icon-document'
        case 'optimize':
          return 'el-icon-data-analysis'
        case 'cleanup':
          return 'el-icon-delete'
        case 'permission':
          return 'el-icon-lock'
        case 'menu':
          return 'el-icon-menu'
        default:
          return 'el-icon-info'
      }
    },
    getStatusClass(status) {
      switch (status) {
        case '成功':
          return 'text-success'
        case '失败':
          return 'text-danger'
        case '警告':
          return 'text-warning'
        default:
          return ''
      }
    }
  }
}
</script>

<style scoped lang="scss">
.home {
  padding: 20px;
  background: #f5f7fa;
  min-height: calc(100vh - 84px);

  .welcome-banner {
    margin-bottom: 20px;
    
    .welcome-card {
      background: linear-gradient(135deg, #1e3a8a 0%, #3b82f6 50%, #60a5fa 100%);
      border-radius: 12px;
      padding: 30px;
      color: white;
      display: flex;
      justify-content: space-between;
      align-items: center;
      box-shadow: 0 8px 32px rgba(30, 58, 138, 0.3);
      
      .welcome-content {
        .welcome-title {
          font-size: 28px;
          font-weight: 600;
          margin: 0 0 10px 0;
        }
        
        .welcome-subtitle {
          font-size: 16px;
          margin: 0 0 15px 0;
          opacity: 0.9;
        }
        
        .welcome-time {
          font-size: 14px;
          opacity: 0.8;
          font-family: 'Courier New', monospace;
        }
      }
      
      .welcome-illustration {
        font-size: 60px;
        opacity: 0.9;
        color: #dbeafe;
        text-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
      }
    }
  }

  .stats-section {
    margin-bottom: 20px;
    
    .stat-card {
      background: white;
      border-radius: 12px;
      padding: 20px;
      display: flex;
      align-items: center;
      box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
      transition: all 0.3s ease;
      
      &:hover {
        transform: translateY(-5px);
        box-shadow: 0 8px 30px rgba(0, 0, 0, 0.12);
      }
      
      .stat-icon {
        width: 60px;
        height: 60px;
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        margin-right: 15px;
        font-size: 24px;
        color: white;
        
        &.users {
          background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        }
        
        &.orders {
          background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
        }
        
        &.revenue {
          background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
        }
        
        &.growth {
          background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
        }
      }
      
      .stat-content {
        min-height: 60px;
        display: flex;
        flex-direction: column;
        justify-content: center;

        .stat-number {
          font-size: 24px;
          font-weight: 600;
          color: #303133;
          margin-bottom: 5px;
        }

        .stat-label {
          font-size: 14px;
          color: #909399;
        }

        .stat-subtext {
          font-size: 12px;
          color: #c0c4cc;
          margin-top: 2px;
        }
      }
    }
  }

  .overview-charts {
    margin-bottom: 20px;
  }

  .quick-actions {
    margin-bottom: 20px;
    
    .action-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
      gap: 15px;
      
      .action-item {
        display: flex;
        flex-direction: column;
        align-items: center;
        padding: 20px;
        border-radius: 8px;
        background: #f8f9fa;
        cursor: pointer;
        transition: all 0.3s ease;
        
        &:hover {
          background: #e3f2fd;
          transform: translateY(-2px);
        }
        
        i {
          font-size: 32px;
          color: #409eff;
          margin-bottom: 10px;
        }
        
        span {
          font-size: 14px;
          color: #606266;
          text-align: center;
        }
      }
    }
  }

  .recent-updates {
    margin-bottom: 20px;
    
    .updates-list {
      .update-item {
        display: flex;
        align-items: center;
        padding: 15px 0;
        border-bottom: 1px solid #ebeef5;
        transition: all 0.3s ease;
        
        &:hover {
          background-color: #f8f9fa;
          border-radius: 8px;
          padding-left: 10px;
          padding-right: 10px;
        }
        
        &:last-child {
          border-bottom: none;
        }
        
        .update-icon {
          width: 40px;
          height: 40px;
          border-radius: 8px;
          background: #ecf5ff;
          display: flex;
          align-items: center;
          justify-content: center;
          margin-right: 15px;
          font-size: 20px;
          color: #409eff;
          transition: all 0.3s ease;
          
          &:hover {
            transform: scale(1.1);
            box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
          }
        }
        
        .update-content {
          flex-grow: 1;
          margin-right: 15px;
          
          .update-text {
            font-size: 15px;
            color: #303133;
            font-weight: 500;
            margin-bottom: 5px;
            line-height: 1.4;
          }
          
          .update-meta {
            font-size: 12px;
            color: #909399;
            display: flex;
            align-items: center;
            
            .update-time {
              margin-right: 10px;
              background: #f0f2f5;
              padding: 2px 6px;
              border-radius: 4px;
            }
            
            .update-user {
              color: #409eff;
              font-weight: 500;
            }
          }
        }
        
        .update-status {
          padding: 4px 8px;
          border-radius: 4px;
          font-size: 12px;
          font-weight: 600;
          min-width: 40px;
          text-align: center;
          
          &.text-success {
            background-color: #f0f9eb;
            color: #67c23a;
            border: 1px solid #c2e7b0;
          }
          
          &.text-danger {
            background-color: #fef0f0;
            color: #f56c6c;
            border: 1px solid #fbc4c4;
          }
          
          &.text-warning {
            background-color: #fdf6ec;
            color: #e6a23c;
            border: 1px solid #f5dab1;
          }
        }
      }
      
      .view-more {
        text-align: center;
        padding: 15px 0;
        color: #409eff;
        cursor: pointer;
        font-size: 14px;
        border-top: 1px solid #ebeef5;
        margin-top: 10px;
        transition: all 0.3s ease;
        
        &:hover {
          background-color: #f8f9fa;
          border-radius: 8px;
          color: #66b1ff;
          
          i {
            transform: translateY(2px);
          }
        }
        
        i {
          margin-right: 5px;
          transition: transform 0.3s ease;
        }
      }
    }
  }

  .system-info {
    &.equal-cards {
      display: flex;
      align-items: stretch;
      .el-col { display: flex; }
      .box-card { width: 100%; display: flex; flex-direction: column; }
      .info-list { flex: 1; }
    }
    .info-list {
      .info-item {
        display: flex;
        justify-content: space-between;
        padding: 12px 0;
        border-bottom: 1px solid #ebeef5;
        
        &:last-child {
          border-bottom: none;
        }
        
        .info-label {
          color: #606266;
          font-weight: 500;
        }
        
        .info-value {
          color: #303133;
        }
      }
    }
    
    .monitor-list {
      .monitor-item {
        display: flex;
        justify-content: space-between;
        padding: 12px 0;
        border-bottom: 1px solid #ebeef5;
        
        &:last-child {
          border-bottom: none;
        }
        
        .monitor-label {
          color: #606266;
          font-weight: 500;
        }
        
        .monitor-value {
          color: #303133;
          
          &.text-warning {
            color: #e6a23c;
            font-weight: 600;
          }
          
          &.text-danger {
            color: #f56c6c;
            font-weight: 600;
          }
        }
      }
    }
  }

  // 响应式设计
  @media (max-width: 768px) {
    .welcome-card {
      flex-direction: column;
      text-align: center;
      
      .welcome-illustration {
        margin-top: 20px;
      }
    }
    
    .action-grid {
      grid-template-columns: repeat(2, 1fr);
    }
    
    .recent-updates {
      .updates-list {
        .update-item {
          flex-direction: column;
          align-items: flex-start;
          padding: 15px;
          
          .update-icon {
            margin-bottom: 10px;
            margin-right: 0;
          }
          
          .update-content {
            margin-right: 0;
            margin-bottom: 10px;
            width: 100%;
          }
          
          .update-status {
            align-self: flex-end;
          }
        }
      }
    }
    
    .system-info {
      .el-col {
        margin-bottom: 20px;
      }
    }
  }
}
</style>

