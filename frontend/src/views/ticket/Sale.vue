<template>
  <div class="sale-container">
    <el-card class="card-container">
      <template #header>
        <span>票务销售</span>
      </template>

      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="销售单号">
          <el-input v-model="searchForm.saleNo" placeholder="请输入销售单号" clearable />
        </el-form-item>
        <el-form-item label="销售类型">
          <el-select 
            v-model.number="searchForm.saleType" 
            placeholder="请选择销售类型" 
            clearable 
            style="width: 150px;"
          >
            <el-option label="在线销售" :value="1" />
            <el-option label="窗口销售" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="销售时间">
          <el-date-picker
            v-model="searchForm.dateRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 400px;"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
          <el-button @click="handleSale">新增销售</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" border>
        <el-table-column prop="saleNo" label="销售单号" width="180" />
        <el-table-column prop="memberNo" label="会员编号" width="150">
          <template #default="{ row }">
            {{ row.memberNo || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="memberName" label="会员姓名" width="120">
          <template #default="{ row }">
            {{ row.memberName || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="ticketTypeId" label="票务类型ID" width="120" />
        <el-table-column prop="quantity" label="数量" width="80" />
        <el-table-column prop="totalAmount" label="总金额" width="120">
          <template #default="{ row }">
            ￥{{ row.totalAmount }}
          </template>
        </el-table-column>
        <el-table-column prop="paymentMethod" label="支付方式" width="100">
          <template #default="{ row }">
            {{ getPaymentMethodText(row.paymentMethod) }}
          </template>
        </el-table-column>
        <el-table-column prop="saleType" label="销售类型" width="100">
          <template #default="{ row }">
            {{ row.saleType === 1 ? '在线' : '窗口' }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="销售时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData"
        @current-change="loadData"
        style="margin-top: 20px;"
      />
    </el-card>

    <!-- 销售对话框 -->
    <el-dialog v-model="saleDialogVisible" title="新增销售" width="600px">
      <el-form :model="saleForm" :rules="saleRules" ref="saleFormRef" label-width="100px">
        <el-form-item label="票务类型" prop="ticketTypeId">
          <el-select v-model="saleForm.ticketTypeId" placeholder="请选择票务类型" style="width: 100%">
            <el-option
              v-for="type in ticketTypes"
              :key="type.id"
              :label="type.typeName"
              :value="type.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="数量" prop="quantity">
          <el-input-number v-model="saleForm.quantity" :min="1" />
        </el-form-item>
        <el-form-item 
          label="会员" 
          :prop="isMemberRequired ? 'memberId' : ''"
          :rules="isMemberRequired ? [{ required: true, message: '月卡/季卡/年卡必须绑定会员', trigger: 'change' }] : []"
        >
          <el-input 
            v-model="memberSearchText" 
            :placeholder="getMemberPlaceholder()"
            :disabled="isMemberDisabled"
            @blur="handleMemberSearch"
            @keyup.enter="handleMemberSearch"
            clearable
          >
            <template #append>
              <el-button @click="handleMemberSearch" :loading="memberSearchLoading" :disabled="isMemberDisabled">搜索</el-button>
            </template>
          </el-input>
          <div v-if="selectedMember" style="margin-top: 10px; padding: 10px; background: #f5f7fa; border-radius: 4px;">
            <div style="display: flex; justify-content: space-between; align-items: center;">
              <div>
                <div><strong>已选择会员：</strong>{{ selectedMember.name }}（{{ selectedMember.memberNo }}）</div>
                <div style="font-size: 12px; color: #909399; margin-top: 5px;">手机号：{{ selectedMember.phone }}</div>
              </div>
              <el-button type="text" size="small" @click="clearMember" :disabled="isMemberDisabled">清除</el-button>
            </div>
          </div>
          <div v-if="isMemberRequired && !selectedMember" style="margin-top: 5px; color: #F56C6C; font-size: 12px;">
            月卡/季卡/年卡必须绑定会员
          </div>
          <div v-if="isMemberDisabled" style="margin-top: 5px; color: #E6A23C; font-size: 12px;">
            <template v-if="saleForm.ticketTypeId">
              <template v-if="ticketTypes.find(t => t.id === saleForm.ticketTypeId)?.times === 1">
                单次票不可绑定会员
              </template>
              <template v-else>
                次卡不可绑定会员
              </template>
            </template>
            <template v-else>
              不可绑定会员
            </template>
          </div>
        </el-form-item>
        <el-form-item label="支付方式" prop="paymentMethod">
          <el-radio-group v-model="saleForm.paymentMethod">
            <el-radio :label="1">现金</el-radio>
            <el-radio :label="2">微信</el-radio>
            <el-radio :label="3">支付宝</el-radio>
            <el-radio :label="4">银行卡</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="销售类型" prop="saleType">
          <el-radio-group v-model="saleForm.saleType">
            <el-radio :label="1">在线销售</el-radio>
            <el-radio :label="2">窗口销售</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="saleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { ticketSaleApi, ticketTypeApi, memberApi } from '@/api'

const tableData = ref([])
const ticketTypes = ref([])
const saleDialogVisible = ref(false)
const saleFormRef = ref(null)
const memberSearchText = ref('')
const selectedMember = ref(null)
const memberSearchLoading = ref(false)

const searchForm = reactive({
  saleNo: '',
  saleType: null,
  dateRange: null
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const saleForm = reactive({
  ticketTypeId: null,
  quantity: 1,
  memberId: null,
  paymentMethod: 1,
  saleType: 2
})

const saleRules = {
  ticketTypeId: [{ required: true, message: '请选择票务类型', trigger: 'change' }],
  quantity: [{ required: true, message: '请输入数量', trigger: 'blur' }],
  paymentMethod: [{ required: true, message: '请选择支付方式', trigger: 'change' }],
  saleType: [{ required: true, message: '请选择销售类型', trigger: 'change' }],
  memberId: [{ required: true, message: '月卡/季卡/年卡必须绑定会员', trigger: 'change' }]
}

// 计算属性：判断当前选择的票务类型是否需要会员
const isMemberRequired = computed(() => {
  if (!saleForm.ticketTypeId) return false
  const selectedType = ticketTypes.value.find(t => t.id === saleForm.ticketTypeId)
  if (!selectedType) return false
  // 月卡/季卡/年卡：times == null && durationDays != null
  return selectedType.times == null && selectedType.durationDays != null
})

// 计算属性：判断当前选择的票务类型是否禁止绑定会员
const isMemberDisabled = computed(() => {
  if (!saleForm.ticketTypeId) return false
  const selectedType = ticketTypes.value.find(t => t.id === saleForm.ticketTypeId)
  if (!selectedType) return false
  // 次卡：times != null && times > 1 && durationDays != null
  const isTimesCard = selectedType.times != null && selectedType.times > 1 && selectedType.durationDays != null
  // 单次票（单次卡）：times == 1 && durationDays == null
  const isSingleTicket = selectedType.times != null && selectedType.times === 1 && selectedType.durationDays == null
  return isTimesCard || isSingleTicket
})

const getMemberPlaceholder = () => {
  if (isMemberRequired.value) {
    return '输入会员编号、手机号或姓名（必填）'
  } else if (isMemberDisabled.value) {
    // 判断是次卡还是单次票
    if (!saleForm.ticketTypeId) return '不可绑定会员'
    const selectedType = ticketTypes.value.find(t => t.id === saleForm.ticketTypeId)
    if (selectedType) {
      const isSingleTicket = selectedType.times != null && selectedType.times === 1 && selectedType.durationDays == null
      return isSingleTicket ? '单次票不可绑定会员' : '次卡不可绑定会员'
    }
    return '不可绑定会员'
  } else {
    return '输入会员编号、手机号或姓名（非会员可不填）'
  }
}

const getPaymentMethodText = (method) => {
  const map = { 1: '现金', 2: '微信', 3: '支付宝', 4: '银行卡' }
  return map[method] || '-'
}

const loadData = async () => {
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      saleNo: searchForm.saleNo || undefined,
      saleType: searchForm.saleType || undefined
    }
    
    // 处理时间范围
    if (searchForm.dateRange && searchForm.dateRange.length === 2) {
      params.startTime = searchForm.dateRange[0]
      params.endTime = searchForm.dateRange[1]
    }
    
    const res = await ticketSaleApi.list(params)
    if (res.data) {
      tableData.value = res.data.records
      pagination.total = res.data.total
    }
  } catch (error) {
    ElMessage.error('加载数据失败')
  }
}

const resetSearch = () => {
  Object.assign(searchForm, {
    saleNo: '',
    saleType: null,
    dateRange: null
  })
  loadData()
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

const loadTicketTypes = async () => {
  try {
    const res = await ticketTypeApi.all()
    if (res.data) {
      ticketTypes.value = res.data
    }
  } catch (error) {
    ElMessage.error('加载票务类型失败')
  }
}

const handleSale = () => {
  saleDialogVisible.value = true
  Object.assign(saleForm, {
    ticketTypeId: null,
    quantity: 1,
    memberId: null,
    paymentMethod: 1,
    saleType: 2
  })
  memberSearchText.value = ''
  selectedMember.value = null
}

// 监听票务类型变化，如果是次卡或单次票则清除会员选择
watch(() => saleForm.ticketTypeId, (newTypeId, oldTypeId) => {
  if (newTypeId) {
    const selectedType = ticketTypes.value.find(t => t.id === newTypeId)
    if (selectedType) {
      // 判断票务类型
      // 次卡：times != null && times > 1 && durationDays != null
      const isTimesCard = selectedType.times != null && selectedType.times > 1 && selectedType.durationDays != null
      // 单次票（单次卡）：times == 1 && durationDays == null
      const isSingleTicket = selectedType.times != null && selectedType.times === 1 && selectedType.durationDays == null
      
      // 次卡和单次票都清除会员选择
      if (isTimesCard || isSingleTicket) {
        clearMember()
      }
    }
  }
})

const handleMemberSearch = async () => {
  if (!memberSearchText.value || !memberSearchText.value.trim()) {
    clearMember()
    return
  }
  
  memberSearchLoading.value = true
  try {
    const searchText = memberSearchText.value.trim()
    // 使用统一的搜索API，支持会员编号、手机号、姓名
    const res = await memberApi.search(searchText)
    if (res.data) {
      selectedMember.value = res.data
      saleForm.memberId = res.data.id
    } else {
      ElMessage.warning('未找到匹配的会员，请检查会员编号、手机号或姓名')
      clearMember()
    }
  } catch (error) {
    const errorMsg = error.response?.data?.message || error.message || '查找会员失败'
    ElMessage.error(errorMsg)
    clearMember()
  } finally {
    memberSearchLoading.value = false
  }
}

const clearMember = () => {
  selectedMember.value = null
  saleForm.memberId = null
  memberSearchText.value = ''
}

const handleSaleSubmit = async () => {
  await saleFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const data = {
          ticketTypeId: saleForm.ticketTypeId,
          quantity: saleForm.quantity,
          memberId: saleForm.memberId || null,
          paymentMethod: saleForm.paymentMethod,
          saleType: saleForm.saleType
        }
        await ticketSaleApi.create(data)
        ElMessage.success('销售成功')
        saleDialogVisible.value = false
        loadData()
      } catch (error) {
        const errorMsg = error.response?.data?.message || error.message || '销售失败'
        ElMessage.error(errorMsg)
      }
    }
  })
}

onMounted(() => {
  loadData()
  loadTicketTypes()
})
</script>

<style scoped lang="scss">
.sale-container {
  .search-form {
    margin-bottom: 20px;
  }
}
</style>

