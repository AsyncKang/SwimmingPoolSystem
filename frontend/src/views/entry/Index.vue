<template>
  <div class="entry-container">
    <el-row :gutter="20">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>入场核销</span>
          </template>
          <el-form :model="entryForm" :rules="entryRules" ref="entryFormRef" label-width="120px">
            <el-form-item label="卡号/票号" prop="cardNo">
              <el-input 
                v-model="entryForm.cardNo" 
                placeholder="请输入会员卡号或销售单号（支持扫码）" 
                @keyup.enter="handleEntry"
                clearable
              />
            </el-form-item>
            <el-form-item label="设备类型">
              <el-radio-group v-model="entryForm.deviceType">
                <el-radio :label="1">闸机</el-radio>
                <el-radio :label="2">手持设备</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleEntry" :loading="entryLoading">确认入场</el-button>
              <el-button @click="resetEntryForm">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>当前场内人数</span>
          </template>
          <div class="count-display">
            <div class="count-value">{{ currentCount }}</div>
            <div class="count-label">人</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card style="margin-top: 20px;">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center;">
          <span>入场记录</span>
          <div>
            <el-select v-model="filterStatus" placeholder="筛选状态" style="width: 120px; margin-right: 10px;" @change="loadData">
              <el-option label="全部" :value="null" />
              <el-option label="已入场" :value="1" />
              <el-option label="已出场" :value="2" />
            </el-select>
            <el-select v-model="filterEntryType" placeholder="筛选类型" style="width: 120px; margin-right: 10px;" @change="loadData">
              <el-option label="全部" :value="null" />
              <el-option label="会员卡" :value="1" />
              <el-option label="单次票" :value="2" />
            </el-select>
            <el-button @click="loadData">刷新</el-button>
          </div>
        </div>
      </template>
      <el-table :data="tableData" border v-loading="tableLoading">
        <el-table-column prop="memberNo" label="会员编号" width="150">
          <template #default="{ row }">
            {{ row.memberNo || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="cardNo" label="会员卡编号" width="180">
          <template #default="{ row }">
            {{ row.cardNo || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="saleNo" label="销售单编号" width="180">
          <template #default="{ row }">
            {{ row.saleNo || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="entryType" label="入场类型" width="100">
          <template #default="{ row }">
            <el-tag :type="row.entryType === 1 ? 'success' : 'warning'">
              {{ row.entryType === 1 ? '会员卡' : '单次票' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="entryTime" label="入场时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.entryTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="exitTime" label="出场时间" width="180">
          <template #default="{ row }">
            {{ row.exitTime ? formatDateTime(row.exitTime) : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="deviceType" label="设备类型" width="100">
          <template #default="{ row }">
            {{ row.deviceType === 1 ? '闸机' : '手持设备' }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '已入场' : '已出场' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 1"
              type="danger"
              size="small"
              @click="handleExit(row)"
            >
              出场
            </el-button>
            <span v-else style="color: #909399;">-</span>
          </template>
        </el-table-column>
      </el-table>
      <div style="margin-top: 20px; text-align: right;">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { entryRecordApi } from '@/api'

const currentCount = ref(0)
const tableData = ref([])
const entryLoading = ref(false)
const tableLoading = ref(false)
const entryFormRef = ref(null)
const filterStatus = ref(null)
const filterEntryType = ref(null)
let timer = null

const pagination = reactive({
  current: 1,
  size: 20,
  total: 0
})

const entryForm = reactive({
  cardNo: '',
  deviceType: 1
})

const entryRules = {
  cardNo: [
    { required: true, message: '请输入会员卡号或销售单号', trigger: 'blur' }
  ]
}

const loadCurrentCount = async () => {
  try {
    const res = await entryRecordApi.currentCount()
    if (res.data !== undefined) {
      currentCount.value = res.data
    }
  } catch (error) {
    console.error('加载当前人数失败:', error)
  }
}

const loadData = async () => {
  tableLoading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size
    }
    if (filterStatus.value !== null) {
      params.status = filterStatus.value
    }
    if (filterEntryType.value !== null) {
      params.entryType = filterEntryType.value
    }
    const res = await entryRecordApi.list(params)
    if (res.data) {
      tableData.value = res.data.records
      pagination.total = res.data.total
    }
  } catch (error) {
    ElMessage.error('加载数据失败')
  } finally {
    tableLoading.value = false
  }
}

const handleEntry = async () => {
  await entryFormRef.value.validate(async (valid) => {
    if (valid) {
      entryLoading.value = true
      try {
        const data = {
          cardNo: entryForm.cardNo.trim(),
          deviceType: entryForm.deviceType
        }
        await entryRecordApi.entry(data)
        ElMessage.success('入场成功')
        resetEntryForm()
        loadCurrentCount()
        loadData()
      } catch (error) {
        const errorMsg = error.response?.data?.message || error.message || '入场失败'
        ElMessage.error(errorMsg)
      } finally {
        entryLoading.value = false
      }
    }
  })
}

const resetEntryForm = () => {
  Object.assign(entryForm, { 
    cardNo: '', 
    deviceType: 1
  })
  entryFormRef.value?.resetFields()
}

const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  const date = new Date(dateTime)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}

const handleExit = async (row) => {
  try {
    await entryRecordApi.exit(row.id)
    ElMessage.success('出场成功')
    loadCurrentCount()
    loadData()
  } catch (error) {
    const errorMsg = error.response?.data?.message || error.message || '出场失败'
    ElMessage.error(errorMsg)
  }
}

onMounted(() => {
  loadCurrentCount()
  loadData()
  // 每30秒刷新一次当前人数
  timer = setInterval(loadCurrentCount, 30000)
})

onUnmounted(() => {
  if (timer) {
    clearInterval(timer)
  }
})
</script>

<style scoped lang="scss">
.entry-container {
  .count-display {
    text-align: center;
    padding: 40px 0;

    .count-value {
      font-size: 60px;
      font-weight: bold;
      color: #409EFF;
      line-height: 1;
    }

    .count-label {
      font-size: 20px;
      color: #909399;
      margin-top: 10px;
    }
  }
}
</style>

