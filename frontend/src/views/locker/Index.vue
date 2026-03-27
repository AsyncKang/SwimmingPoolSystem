<template>
  <div class="locker-container">
    <el-card class="card-container">
      <template #header>
        <div class="card-header">
          <span>储物柜管理</span>
          <el-button type="primary" @click="handleAdd">新增储物柜</el-button>
        </div>
      </template>

      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="储物柜编号">
          <el-input v-model="searchForm.lockerNo" placeholder="请输入储物柜编号" clearable />
        </el-form-item>
        <el-form-item label="区域">
          <el-input v-model="searchForm.area" placeholder="请输入区域" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select 
            v-model.number="searchForm.status" 
            placeholder="请选择状态" 
            clearable 
            style="width: 150px;"
          >
            <el-option label="空闲" :value="0" />
            <el-option label="使用中" :value="1" />
            <el-option label="故障" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" border>
        <el-table-column prop="lockerNo" label="储物柜编号" width="150" />
        <el-table-column prop="area" label="区域" width="150" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="openMethod" label="开锁方式" width="120">
          <template #default="{ row }">
            {{ row.openMethod === 1 ? '手环' : row.openMethod === 2 ? '二维码' : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="bindCode" label="绑定码" width="150" />
        <el-table-column prop="startTime" label="开始时间" width="180" />
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 0"
              type="success"
              size="small"
              @click="handleAssign(row)"
            >
              分配
            </el-button>
            <el-button
              v-if="row.status === 1"
              type="warning"
              size="small"
              @click="handleRelease(row)"
            >
              释放
            </el-button>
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
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="储物柜编号" prop="lockerNo">
          <el-input v-model="form.lockerNo" />
        </el-form-item>
        <el-form-item label="区域" prop="area">
          <el-select v-model="form.area" placeholder="请选择区域" style="width: 100%">
            <el-option label="男更衣室" value="男更衣室" />
            <el-option label="女更衣室" value="女更衣室" />
            <el-option label="公共区域" value="公共区域" />
            <el-option label="VIP区域" value="VIP区域" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :label="0">空闲</el-radio>
            <el-radio :label="1">使用中</el-radio>
            <el-radio :label="2">故障</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 分配对话框 -->
    <el-dialog v-model="assignDialogVisible" title="分配储物柜" width="500px">
      <el-form :model="assignForm" :rules="assignRules" ref="assignFormRef" label-width="120px">
        <el-form-item label="开锁方式" prop="openMethod">
          <el-radio-group v-model="assignForm.openMethod">
            <el-radio :label="1">手环</el-radio>
            <el-radio :label="2">二维码</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="绑定码" prop="bindCode">
          <el-input v-model="assignForm.bindCode" placeholder="请输入手环号或二维码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="assignDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAssignSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { lockerApi } from '@/api'

const tableData = ref([])
const dialogVisible = ref(false)
const assignDialogVisible = ref(false)
const dialogTitle = ref('新增储物柜')
const formRef = ref(null)
const assignFormRef = ref(null)
let currentLockerId = null

const searchForm = reactive({
  lockerNo: '',
  area: '',
  status: null
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const form = reactive({
  id: null,
  lockerNo: '',
  area: '',
  status: 0
})

const assignForm = reactive({
  openMethod: 1,
  bindCode: ''
})

const rules = {
  lockerNo: [{ required: true, message: '请输入储物柜编号', trigger: 'blur' }],
  area: [{ required: true, message: '请选择区域', trigger: 'change' }]
}

const assignRules = {
  openMethod: [{ required: true, message: '请选择开锁方式', trigger: 'change' }],
  bindCode: [{ required: true, message: '请输入绑定码', trigger: 'blur' }]
}

const getStatusText = (status) => {
  const map = { 0: '空闲', 1: '使用中', 2: '故障' }
  return map[status] || '-'
}

const getStatusType = (status) => {
  const map = { 0: 'success', 1: 'warning', 2: 'danger' }
  return map[status] || ''
}

const loadData = async () => {
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      ...searchForm
    }
    const res = await lockerApi.list(params)
    if (res.data) {
      tableData.value = res.data.records
      pagination.total = res.data.total
    }
  } catch (error) {
    ElMessage.error('加载数据失败')
  }
}

const resetSearch = () => {
  Object.assign(searchForm, { lockerNo: '', area: '', status: null })
  loadData()
}

const handleAdd = () => {
  dialogTitle.value = '新增储物柜'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑储物柜'
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleAssign = (row) => {
  currentLockerId = row.id
  Object.assign(assignForm, {
    openMethod: 1,
    bindCode: ''
  })
  assignDialogVisible.value = true
}

const handleRelease = async (row) => {
  try {
    await ElMessageBox.confirm('确定要释放该储物柜吗？', '提示', {
      type: 'warning'
    })
    await lockerApi.release(row.id)
    ElMessage.success('释放成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('释放失败')
    }
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该储物柜吗？', '提示', {
      type: 'warning'
    })
    await lockerApi.delete(row.id)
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
    lockerNo: '',
    area: '',
    status: 0
  })
  formRef.value?.resetFields()
}

const handleSubmit = async () => {
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (form.id) {
          await lockerApi.update(form)
          ElMessage.success('更新成功')
        } else {
          await lockerApi.create(form)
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

const handleAssignSubmit = async () => {
  await assignFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const locker = tableData.value.find(l => l.id === currentLockerId)
        const data = {
          lockerId: currentLockerId,
          openMethod: assignForm.openMethod,
          bindCode: assignForm.bindCode.trim(),
          area: locker?.area
        }
        await lockerApi.assign(data)
        ElMessage.success('分配成功')
        assignDialogVisible.value = false
        loadData()
      } catch (error) {
        ElMessage.error('分配失败')
      }
    }
  })
}

onMounted(() => {
  loadData()
})
</script>

<style scoped lang="scss">
.locker-container {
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

