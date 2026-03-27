<template>
  <div class="dashboard">
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6" v-for="stat in stats" :key="stat.title">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" :style="{ backgroundColor: stat.color }">
              <el-icon :size="30"><component :is="stat.icon" /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stat.value }}</div>
              <div class="stat-title">{{ stat.title }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="charts-row">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>入场人数统计</span>
          </template>
          <div id="entryChart" style="height: 300px;"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>销售金额统计</span>
          </template>
          <div id="salesChart" style="height: 300px;"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { statisticsApi, entryRecordApi } from '@/api'
import * as echarts from 'echarts'

const stats = ref([
  { title: '当前场内人数', value: 0, icon: 'User', color: '#409EFF' },
  { title: '今日入场', value: 0, icon: 'Key', color: '#67C23A' },
  { title: '今日销售', value: '￥0', icon: 'Wallet', color: '#E6A23C' },
  { title: '会员总数', value: 0, icon: 'UserFilled', color: '#F56C6C' }
])

let entryChart = null
let salesChart = null
let resizeHandler = null

onMounted(async () => {
  await loadDashboardData()
})

const loadDashboardData = async () => {
  try {
    const res = await statisticsApi.dashboard()
    if (res.data) {
      const data = res.data
      // 更新统计数据
      stats.value[0].value = data.currentInsideCount || 0
      stats.value[1].value = data.today?.entryCount || 0
      const todaySales = parseFloat(data.today?.ticketSalesAmount || 0)
      stats.value[2].value = `￥${todaySales.toFixed(2)}`
      stats.value[3].value = data.today?.memberCount || 0
      
      // 初始化图表（使用真实数据）
      initCharts(data.weekData)
    }
  } catch (error) {
    console.error('加载数据失败:', error)
    // 即使加载失败也初始化图表（显示空数据）
    initCharts(null)
  }
}

const initCharts = (weekData) => {
  // 处理最近7天的数据
  const dates = []
  const entryData = []
  const salesData = []
  
  // 获取最近7天的日期列表
  const today = new Date()
  const weekList = []
  
  // 生成最近7天的日期列表
  for (let i = 6; i >= 0; i--) {
    const date = new Date(today)
    date.setDate(date.getDate() - i)
    const dateStr = formatDate(date)
    weekList.push(dateStr)
  }
  
  // 将统计数据按日期映射
  const dataMap = new Map()
  if (weekData && weekData.list && Array.isArray(weekData.list)) {
    weekData.list.forEach(item => {
      // 处理日期格式：可能是 "YYYY-MM-DD" 或 "YYYY-MM-DDTHH:mm:ss" 格式
      let dateStr = item.statDate
      if (dateStr && dateStr.includes('T')) {
        dateStr = dateStr.split('T')[0]
      }
      if (dateStr) {
        dataMap.set(dateStr, item)
      }
    })
  }
  
  // 填充数据（如果某天没有数据，则填充0）
  weekList.forEach(dateStr => {
    const stat = dataMap.get(dateStr)
    dates.push(formatDateDisplay(dateStr))
    entryData.push(stat ? (stat.entryCount || 0) : 0)
    const salesAmount = stat ? (stat.ticketSalesAmount || 0) : 0
    salesData.push(typeof salesAmount === 'string' ? parseFloat(salesAmount) : salesAmount)
  })
  
  // 入场人数统计图表
  if (!entryChart) {
    entryChart = echarts.init(document.getElementById('entryChart'))
  }
  entryChart.setOption({
    tooltip: { 
      trigger: 'axis',
      formatter: (params) => {
        const param = params[0]
        return `${param.name}<br/>入场人数: ${param.value}人`
      }
    },
    xAxis: { 
      type: 'category', 
      data: dates,
      axisLabel: {
        rotate: 45
      }
    },
    yAxis: { 
      type: 'value',
      name: '人数'
    },
    series: [{
      name: '入场人数',
      data: entryData,
      type: 'line',
      smooth: true,
      itemStyle: {
        color: '#409EFF'
      },
      areaStyle: {
        color: {
          type: 'linear',
          x: 0,
          y: 0,
          x2: 0,
          y2: 1,
          colorStops: [{
            offset: 0, color: 'rgba(64, 158, 255, 0.3)'
          }, {
            offset: 1, color: 'rgba(64, 158, 255, 0.1)'
          }]
        }
      }
    }]
  })

  // 销售金额统计图表
  if (!salesChart) {
    salesChart = echarts.init(document.getElementById('salesChart'))
  }
  salesChart.setOption({
    tooltip: { 
      trigger: 'axis',
      formatter: (params) => {
        const param = params[0]
        return `${param.name}<br/>销售金额: ￥${param.value.toFixed(2)}`
      }
    },
    xAxis: { 
      type: 'category', 
      data: dates,
      axisLabel: {
        rotate: 45
      }
    },
    yAxis: { 
      type: 'value',
      name: '金额(元)'
    },
    series: [{
      name: '销售金额',
      data: salesData,
      type: 'bar',
      itemStyle: {
        color: '#67C23A'
      }
    }]
  })
  
  // 窗口大小改变时重新调整图表大小
  if (!resizeHandler) {
    resizeHandler = () => {
      entryChart?.resize()
      salesChart?.resize()
    }
    window.addEventListener('resize', resizeHandler)
  }
}

onBeforeUnmount(() => {
  // 清理事件监听器
  if (resizeHandler) {
    window.removeEventListener('resize', resizeHandler)
    resizeHandler = null
  }
  // 销毁图表实例
  entryChart?.dispose()
  salesChart?.dispose()
  entryChart = null
  salesChart = null
})

const formatDate = (date) => {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

const formatDateDisplay = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const month = date.getMonth() + 1
  const day = date.getDate()
  const weekdays = ['日', '一', '二', '三', '四', '五', '六']
  const weekday = weekdays[date.getDay()]
  return `${month}/${day} 周${weekday}`
}
</script>

<style scoped lang="scss">
.dashboard {
  .stats-row {
    margin-bottom: 20px;
  }

  .stat-card {
    .stat-content {
      display: flex;
      align-items: center;
      gap: 20px;

      .stat-icon {
        width: 60px;
        height: 60px;
        border-radius: 8px;
        display: flex;
        align-items: center;
        justify-content: center;
        color: #fff;
      }

      .stat-info {
        .stat-value {
          font-size: 24px;
          font-weight: bold;
          color: #303133;
          margin-bottom: 5px;
        }

        .stat-title {
          font-size: 14px;
          color: #909399;
        }
      }
    }
  }

  .charts-row {
    margin-top: 20px;
  }
}
</style>

