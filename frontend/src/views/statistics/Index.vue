<template>
  <div class="statistics-container">
    <el-card class="card-container">
      <template #header>
        <span>经营数据分析</span>
      </template>

      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="统计类型">
          <el-radio-group v-model="searchForm.statType" @change="handleStatTypeChange">
            <el-radio-button label="daily">日统计</el-radio-button>
            <el-radio-button label="monthly">月统计</el-radio-button>
            <el-radio-button label="yearly">年统计</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="开始日期">
          <el-date-picker
            v-model="searchForm.startDate"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="选择开始日期"
          />
        </el-form-item>
        <el-form-item label="结束日期">
          <el-date-picker
            v-model="searchForm.endDate"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="选择结束日期"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 统计汇总 -->
      <el-row :gutter="20" class="summary-row">
        <el-col :span="6">
          <el-card class="summary-card">
            <div class="summary-item">
              <div class="summary-label">票务销售数量</div>
              <div class="summary-value">{{ summary.totalTicketCount }}</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="summary-card">
            <div class="summary-item">
              <div class="summary-label">票务销售金额</div>
              <div class="summary-value">￥{{ summary.totalTicketAmount }}</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="summary-card">
            <div class="summary-item">
              <div class="summary-label">课程销售数量</div>
              <div class="summary-value">{{ summary.totalCourseCount }}</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="summary-card">
            <div class="summary-item">
              <div class="summary-label">课程销售金额</div>
              <div class="summary-value">￥{{ summary.totalCourseAmount }}</div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="20" class="summary-row">
        <el-col :span="6">
          <el-card class="summary-card">
            <div class="summary-item">
              <div class="summary-label">总入场人数</div>
              <div class="summary-value">{{ summary.totalEntryCount }}</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="summary-card">
            <div class="summary-item">
              <div class="summary-label">总收入</div>
              <div class="summary-value total">￥{{ summary.totalAmount }}</div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 图表 -->
      <el-row :gutter="20" class="charts-row">
        <el-col :span="12">
          <el-card>
            <template #header>
              <span>入场人数趋势</span>
            </template>
            <div id="entryChart" style="height: 300px;"></div>
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card>
            <template #header>
              <span>销售金额趋势</span>
            </template>
            <div id="salesChart" style="height: 300px;"></div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 数据表格 -->
      <el-card style="margin-top: 20px;">
        <template #header>
          <span>详细数据</span>
        </template>
        <el-table :data="tableData" border v-loading="tableLoading">
          <el-table-column prop="statDate" label="日期" width="120">
            <template #default="{ row }">
              {{ formatTableDate(row.statDate) }}
            </template>
          </el-table-column>
          <el-table-column prop="ticketSalesCount" label="票务销售数量" width="120" />
          <el-table-column prop="ticketSalesAmount" label="票务销售金额" width="120">
            <template #default="{ row }">
              ￥{{ parseFloat(row.ticketSalesAmount || 0).toFixed(2) }}
            </template>
          </el-table-column>
          <el-table-column prop="entryCount" label="入场人数" width="100">
            <template #default="{ row }">
              {{ row.entryCount || 0 }}
            </template>
          </el-table-column>
          <el-table-column prop="courseSalesCount" label="课程销售数量" width="120">
            <template #default="{ row }">
              {{ row.courseSalesCount || 0 }}
            </template>
          </el-table-column>
          <el-table-column prop="courseSalesAmount" label="课程销售金额" width="120">
            <template #default="{ row }">
              ￥{{ parseFloat(row.courseSalesAmount || 0).toFixed(2) }}
            </template>
          </el-table-column>
          <el-table-column prop="memberCount" label="会员总数" width="100" />
          <el-table-column prop="newMemberCount" label="新增会员" width="100" />
        </el-table>
      </el-card>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { statisticsApi } from '@/api'
import * as echarts from 'echarts'

const tableData = ref([])
const summary = reactive({
  totalTicketCount: 0,
  totalTicketAmount: '0.00',
  totalCourseCount: 0,
  totalCourseAmount: '0.00',
  totalEntryCount: 0,
  totalAmount: '0.00'
})

const searchForm = reactive({
  statType: 'daily',
  startDate: '',
  endDate: ''
})

let entryChart = null
let salesChart = null
const tableLoading = ref(false)

const initCharts = () => {
  nextTick(() => {
    if (!entryChart) {
      entryChart = echarts.init(document.getElementById('entryChart'))
    }
    if (!salesChart) {
      salesChart = echarts.init(document.getElementById('salesChart'))
    }

    // 处理日期格式
    const formatDate = (dateStr) => {
      if (!dateStr) return ''
      const date = new Date(dateStr)
      const month = date.getMonth() + 1
      const day = date.getDate()
      if (searchForm.statType === 'daily') {
        return `${month}/${day}`
      } else if (searchForm.statType === 'monthly') {
        return `${date.getFullYear()}-${String(month).padStart(2, '0')}`
      } else {
        return `${date.getFullYear()}`
      }
    }

    // 入场人数图表
    const entryDates = tableData.value.map(item => formatDate(item.statDate))
    const entryCounts = tableData.value.map(item => item.entryCount || 0)
    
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
        data: entryDates.length > 0 ? entryDates : ['暂无数据'],
        axisLabel: {
          rotate: entryDates.length > 7 ? 45 : 0
        }
      },
      yAxis: { 
        type: 'value',
        name: '人数'
      },
      series: [{
        name: '入场人数',
        data: entryCounts.length > 0 ? entryCounts : [0],
        type: 'line',
        smooth: true,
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
        },
        itemStyle: {
          color: '#409EFF'
        }
      }]
    })

    // 销售金额图表
    const ticketAmounts = tableData.value.map(item => parseFloat(item.ticketSalesAmount || 0))
    const courseAmounts = tableData.value.map(item => parseFloat(item.courseSalesAmount || 0))
    
    salesChart.setOption({
      tooltip: { 
        trigger: 'axis',
        formatter: (params) => {
          let result = params[0].name + '<br/>'
          params.forEach(param => {
            result += `${param.seriesName}: ￥${param.value.toFixed(2)}<br/>`
          })
          return result
        }
      },
      legend: {
        data: ['票务销售', '课程销售']
      },
      xAxis: {
        type: 'category',
        data: entryDates.length > 0 ? entryDates : ['暂无数据'],
        axisLabel: {
          rotate: entryDates.length > 7 ? 45 : 0
        }
      },
      yAxis: { 
        type: 'value',
        name: '金额(元)'
      },
      series: [
        {
          name: '票务销售',
          data: ticketAmounts.length > 0 ? ticketAmounts : [0],
          type: 'bar',
          itemStyle: {
            color: '#409EFF'
          }
        },
        {
          name: '课程销售',
          data: courseAmounts.length > 0 ? courseAmounts : [0],
          type: 'bar',
          itemStyle: {
            color: '#67C23A'
          }
        }
      ]
    })
    
    // 窗口大小改变时重新调整图表大小
    window.addEventListener('resize', () => {
      entryChart?.resize()
      salesChart?.resize()
    })
  })
}

const loadData = async () => {
  if (!searchForm.startDate || !searchForm.endDate) {
    ElMessage.warning('请选择开始日期和结束日期')
    return
  }

  tableLoading.value = true
  try {
    let res
    if (searchForm.statType === 'daily') {
      res = await statisticsApi.daily(searchForm.startDate, searchForm.endDate)
    } else if (searchForm.statType === 'monthly') {
      res = await statisticsApi.monthly(searchForm.startDate, searchForm.endDate)
    } else {
      res = await statisticsApi.yearly(searchForm.startDate, searchForm.endDate)
    }

    if (res.data) {
      tableData.value = res.data.list || []
      summary.totalTicketCount = res.data.totalTicketCount || 0
      summary.totalTicketAmount = parseFloat(res.data.totalTicketAmount || 0).toFixed(2)
      summary.totalCourseCount = res.data.totalCourseCount || 0
      summary.totalCourseAmount = parseFloat(res.data.totalCourseAmount || 0).toFixed(2)
      summary.totalEntryCount = res.data.totalEntryCount || 0
      summary.totalAmount = parseFloat(res.data.totalAmount || 0).toFixed(2)
      initCharts()
    }
  } catch (error) {
    ElMessage.error('加载数据失败')
  } finally {
    tableLoading.value = false
  }
}

const formatTableDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

const resetSearch = () => {
  const today = new Date()
  const lastWeek = new Date(today.getTime() - 7 * 24 * 60 * 60 * 1000)
  searchForm.startDate = lastWeek.toISOString().split('T')[0]
  searchForm.endDate = today.toISOString().split('T')[0]
  loadData()
}

const handleStatTypeChange = () => {
  const today = new Date()
  if (searchForm.statType === 'daily') {
    const lastWeek = new Date(today.getTime() - 7 * 24 * 60 * 60 * 1000)
    searchForm.startDate = lastWeek.toISOString().split('T')[0]
    searchForm.endDate = today.toISOString().split('T')[0]
  } else if (searchForm.statType === 'monthly') {
    const lastMonth = new Date(today.getFullYear(), today.getMonth() - 1, 1)
    searchForm.startDate = lastMonth.toISOString().split('T')[0]
    searchForm.endDate = today.toISOString().split('T')[0]
  } else {
    const lastYear = new Date(today.getFullYear() - 1, 0, 1)
    searchForm.startDate = lastYear.toISOString().split('T')[0]
    searchForm.endDate = today.toISOString().split('T')[0]
  }
  // 自动加载数据
  if (searchForm.startDate && searchForm.endDate) {
    loadData()
  }
}

onMounted(() => {
  const today = new Date()
  const lastWeek = new Date(today.getTime() - 7 * 24 * 60 * 60 * 1000)
  searchForm.startDate = lastWeek.toISOString().split('T')[0]
  searchForm.endDate = today.toISOString().split('T')[0]
  loadData()
})
</script>

<style scoped lang="scss">
.statistics-container {
  .search-form {
    margin-bottom: 20px;
  }

  .summary-row {
    margin-bottom: 20px;
  }

  .summary-card {
    .summary-item {
      text-align: center;

      .summary-label {
        font-size: 14px;
        color: #909399;
        margin-bottom: 10px;
      }

      .summary-value {
        font-size: 24px;
        font-weight: bold;
        color: #409EFF;

        &.total {
          font-size: 28px;
          color: #67C23A;
        }
      }
    }
  }

  .charts-row {
    margin-top: 20px;
  }
}
</style>

