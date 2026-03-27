<template>
  <div class="member-container">
    <el-card class="card-container">
      <template #header>
        <div class="card-header">
          <span>会员管理</span>
          <el-button type="primary" @click="handleAdd">新增会员</el-button>
        </div>
      </template>

      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="姓名">
          <el-input v-model="searchForm.name" placeholder="请输入姓名" clearable />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="searchForm.phone" placeholder="请输入手机号" clearable />
        </el-form-item>
        <el-form-item label="会员编号">
          <el-input v-model="searchForm.memberNo" placeholder="请输入会员编号" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" border class="table-container">
        <el-table-column prop="memberNo" label="会员编号" width="150" />
        <el-table-column prop="name" label="姓名" width="120" />
        <el-table-column prop="phone" label="手机号" width="150" />
        <el-table-column prop="gender" label="性别" width="80">
          <template #default="{ row }">
            {{ row.gender === 1 ? '男' : row.gender === 2 ? '女' : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="memberLevel" label="会员等级" width="100">
          <template #default="{ row }">
            {{ getMemberLevelText(row.memberLevel) }}
          </template>
        </el-table-column>
        <el-table-column prop="points" label="积分" width="100" />
        <el-table-column prop="totalConsumption" label="累计消费" width="120">
          <template #default="{ row }">
            ￥{{ parseFloat(row.totalConsumption || 0).toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button type="info" size="small" @click="handleDetail(row)">详情</el-button>
            <el-button type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData"
        @current-change="loadData"
        style="margin-top: 20px; justify-content: flex-end;"
      />
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      @close="resetForm"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入11位手机号" maxlength="11" />
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.gender">
            <el-radio :label="1">男</el-radio>
            <el-radio :label="2">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="生日">
          <el-date-picker v-model="form.birthday" type="date" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="身份证号">
          <el-input v-model="form.idCard" />
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="form.address" type="textarea" />
        </el-form-item>
        <el-form-item label="会员等级">
          <el-select v-model="form.memberLevel">
            <el-option label="普通" :value="1" />
            <el-option label="银卡" :value="2" />
            <el-option label="金卡" :value="3" />
            <el-option label="钻石" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">正常</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 会员详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="会员详情"
      width="900px"
    >
      <el-tabs v-model="activeTab">
        <!-- 基本信息 -->
        <el-tab-pane label="基本信息" name="info">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="会员编号">{{ memberDetail.member?.memberNo }}</el-descriptions-item>
            <el-descriptions-item label="姓名">{{ memberDetail.member?.name }}</el-descriptions-item>
            <el-descriptions-item label="手机号">{{ memberDetail.member?.phone }}</el-descriptions-item>
            <el-descriptions-item label="性别">
              {{ memberDetail.member?.gender === 1 ? '男' : memberDetail.member?.gender === 2 ? '女' : '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="会员等级">
              {{ getMemberLevelText(memberDetail.member?.memberLevel) }}
            </el-descriptions-item>
            <el-descriptions-item label="积分">
              <span style="color: #E6A23C; font-weight: bold;">{{ memberDetail.member?.points || 0 }}</span>
              <span style="font-size: 12px; color: #909399; margin-left: 10px;">（积分根据消费自动增长）</span>
            </el-descriptions-item>
            <el-descriptions-item label="累计消费">
              ￥{{ parseFloat(memberDetail.member?.totalConsumption || 0).toFixed(2) }}
            </el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag :type="memberDetail.member?.status === 1 ? 'success' : 'danger'">
                {{ memberDetail.member?.status === 1 ? '正常' : '禁用' }}
              </el-tag>
            </el-descriptions-item>
          </el-descriptions>
        </el-tab-pane>

        <!-- 会员卡信息 -->
        <el-tab-pane label="会员卡信息" name="cards">
          <el-table :data="memberDetail.memberCards || []" border>
            <el-table-column prop="cardNo" label="卡号" width="180" />
            <el-table-column prop="ticketTypeName" label="会员卡类型" width="150">
              <template #default="{ row }">
                {{ row.ticketTypeName || '-' }}
              </template>
            </el-table-column>
            <el-table-column prop="startDate" label="开始日期" width="120">
              <template #default="{ row }">
                {{ row.startDate || '-' }}
              </template>
            </el-table-column>
            <el-table-column prop="endDate" label="结束日期" width="120">
              <template #default="{ row }">
                <span :style="{ color: isExpired(row.endDate) ? '#F56C6C' : '#67C23A' }">
                  {{ row.endDate || '-' }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getCardStatusType(row.status)">
                  {{ getCardStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="purchaseTime" label="购买时间" width="180">
              <template #default="{ row }">
                {{ formatDateTime(row.purchaseTime) }}
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <!-- 消费记录 -->
        <el-tab-pane label="消费记录" name="consumption">
          <el-table :data="memberDetail.ticketSales || []" border>
            <el-table-column prop="saleNo" label="销售单号" width="180" />
            <el-table-column prop="totalAmount" label="消费金额" width="120">
              <template #default="{ row }">
                ￥{{ parseFloat(row.totalAmount || 0).toFixed(2) }}
              </template>
            </el-table-column>
            <el-table-column prop="quantity" label="数量" width="80" />
            <el-table-column prop="paymentMethod" label="支付方式" width="120">
              <template #default="{ row }">
                {{ getPaymentMethodText(row.paymentMethod) }}
              </template>
            </el-table-column>
            <el-table-column prop="saleType" label="销售类型" width="120">
              <template #default="{ row }">
                {{ row.saleType === 1 ? '在线销售' : '窗口销售' }}
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="消费时间" width="180">
              <template #default="{ row }">
                {{ formatDateTime(row.createTime) }}
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { memberApi } from '@/api'

const tableData = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('新增会员')
const formRef = ref(null)
const detailDialogVisible = ref(false)
const activeTab = ref('info')
const memberDetail = ref({
  member: null,
  memberCards: [],
  ticketSales: []
})

const searchForm = reactive({
  name: '',
  phone: '',
  memberNo: ''
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const form = reactive({
  id: null,
  name: '',
  phone: '',
  gender: null,
  birthday: null,
  idCard: '',
  address: '',
  memberLevel: 1,
  status: 1
})

const rules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号必须是11位数字且以1开头', trigger: 'blur' }
  ]
}

const getMemberLevelText = (level) => {
  const map = { 1: '普通', 2: '银卡', 3: '金卡', 4: '钻石' }
  return map[level] || '-'
}

const loadData = async () => {
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      ...searchForm
    }
    const res = await memberApi.list(params)
    if (res.data) {
      tableData.value = res.data.records
      pagination.total = res.data.total
    }
  } catch (error) {
    ElMessage.error('加载数据失败')
  }
}

const resetSearch = () => {
  Object.assign(searchForm, { name: '', phone: '', memberNo: '' })
  loadData()
}

const handleAdd = () => {
  dialogTitle.value = '新增会员'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑会员'
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该会员吗？', '提示', {
      type: 'warning'
    })
    await memberApi.delete(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleDetail = async (row) => {
  try {
    const res = await memberApi.detailWithCards(row.id)
    if (res.data) {
      memberDetail.value = res.data
      detailDialogVisible.value = true
      activeTab.value = 'info'
    }
  } catch (error) {
    ElMessage.error('加载会员详情失败')
  }
}


const isExpired = (endDate) => {
  if (!endDate) return false
  return new Date(endDate) < new Date()
}

const getCardStatusText = (status) => {
  const map = { 1: '有效', 2: '已用完', 3: '已过期', 0: '已退卡' }
  return map[status] || '-'
}

const getCardStatusType = (status) => {
  const map = { 1: 'success', 2: 'warning', 3: 'danger', 0: 'info' }
  return map[status] || ''
}

const getPaymentMethodText = (method) => {
  const map = { 1: '现金', 2: '微信', 3: '支付宝', 4: '银行卡' }
  return map[method] || '-'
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

const resetForm = () => {
  Object.assign(form, {
    id: null,
    name: '',
    phone: '',
    gender: null,
    birthday: null,
    idCard: '',
    address: '',
    memberLevel: 1,
    status: 1
  })
  formRef.value?.resetFields()
}

const handleSubmit = async () => {
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (form.id) {
          await memberApi.update(form)
          ElMessage.success('更新成功')
        } else {
          await memberApi.create(form)
          ElMessage.success('创建成功')
        }
        dialogVisible.value = false
        loadData()
      } catch (error) {
        const errorMsg = error.response?.data?.message || error.message || '操作失败'
        ElMessage.error(errorMsg)
      }
    }
  })
}

onMounted(() => {
  loadData()
})
</script>

<style scoped lang="scss">
.member-container {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .search-form {
    margin-bottom: 20px;
  }
}
</style>

