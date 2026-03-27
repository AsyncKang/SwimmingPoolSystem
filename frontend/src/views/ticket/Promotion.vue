<template>
  <div class="promotion-container">
    <el-card class="card-container">
      <template #header>
        <div class="card-header">
          <span>促销活动管理</span>
          <el-button type="primary" @click="handleAdd">新增活动</el-button>
        </div>
      </template>

      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="活动名称">
          <el-input v-model="searchForm.promotionName" placeholder="请输入活动名称" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select 
            v-model.number="searchForm.status" 
            placeholder="请选择状态" 
            clearable 
            style="width: 150px;"
          >
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" border>
        <el-table-column prop="promotionName" label="活动名称" width="200" />
        <el-table-column prop="ticketTypeId" label="适用票务类型" width="150">
          <template #default="{ row }">
            {{ row.ticketTypeId ? `类型ID: ${row.ticketTypeId}` : '全部类型' }}
          </template>
        </el-table-column>
        <el-table-column prop="discountType" label="折扣类型" width="120">
          <template #default="{ row }">
            {{ row.discountType === 1 ? '固定金额' : '百分比' }}
          </template>
        </el-table-column>
        <el-table-column prop="discountValue" label="折扣值" width="120">
          <template #default="{ row }">
            {{ row.discountType === 1 ? `￥${row.discountValue}` : `${row.discountValue}%` }}
          </template>
        </el-table-column>
        <el-table-column prop="startTime" label="开始时间" width="180" />
        <el-table-column prop="endTime" label="结束时间" width="180" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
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
        style="margin-top: 20px;"
      />
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      @close="resetForm"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="120px">
        <el-form-item label="活动名称" prop="promotionName">
          <el-input v-model="form.promotionName" />
        </el-form-item>
        <el-form-item label="适用票务类型">
          <el-select v-model="form.ticketTypeId" placeholder="不选择表示适用全部类型" clearable style="width: 100%">
            <el-option
              v-for="type in ticketTypes"
              :key="type.id"
              :label="type.typeName"
              :value="type.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="折扣类型" prop="discountType">
          <el-radio-group v-model="form.discountType">
            <el-radio :label="1">固定金额</el-radio>
            <el-radio :label="2">百分比</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="折扣值" prop="discountValue">
          <el-input-number
            v-model="form.discountValue"
            :min="0"
            :precision="2"
            :max="form.discountType === 2 ? 100 : undefined"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker
            v-model="form.startTime"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker
            v-model="form.endTime"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { promotionApi, ticketTypeApi } from '@/api'

const tableData = ref([])
const ticketTypes = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('新增活动')
const formRef = ref(null)

const searchForm = reactive({
  promotionName: '',
  status: null
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const form = reactive({
  id: null,
  promotionName: '',
  ticketTypeId: null,
  discountType: 1,
  discountValue: 0,
  startTime: '',
  endTime: '',
  status: 1
})

const rules = {
  promotionName: [{ required: true, message: '请输入活动名称', trigger: 'blur' }],
  discountType: [{ required: true, message: '请选择折扣类型', trigger: 'change' }],
  discountValue: [{ required: true, message: '请输入折扣值', trigger: 'blur' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }]
}

const loadData = async () => {
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      ...searchForm
    }
    const res = await promotionApi.list(params)
    if (res.data) {
      tableData.value = res.data.records
      pagination.total = res.data.total
    }
  } catch (error) {
    ElMessage.error('加载数据失败')
  }
}

const loadTicketTypes = async () => {
  try {
    const res = await ticketTypeApi.all()
    if (res.data) {
      ticketTypes.value = res.data
    }
  } catch (error) {
    console.error('加载票务类型失败:', error)
  }
}

const resetSearch = () => {
  Object.assign(searchForm, { promotionName: '', status: null })
  loadData()
}

const handleAdd = () => {
  dialogTitle.value = '新增活动'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑活动'
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该促销活动吗？', '提示', {
      type: 'warning'
    })
    await promotionApi.delete(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const resetForm = () => {
  Object.assign(form, {
    id: null,
    promotionName: '',
    ticketTypeId: null,
    discountType: 1,
    discountValue: 0,
    startTime: '',
    endTime: '',
    status: 1
  })
  formRef.value?.resetFields()
}

const handleSubmit = async () => {
  await formRef.value.validate(async (valid) => {
    if (valid) {
      if (new Date(form.startTime) >= new Date(form.endTime)) {
        ElMessage.error('结束时间必须晚于开始时间')
        return
      }
      try {
        if (form.id) {
          await promotionApi.update(form)
          ElMessage.success('更新成功')
        } else {
          await promotionApi.create(form)
          ElMessage.success('创建成功')
        }
        dialogVisible.value = false
        loadData()
      } catch (error) {
        ElMessage.error('操作失败')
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
.promotion-container {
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

