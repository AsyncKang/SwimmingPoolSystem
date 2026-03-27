<template>
  <div class="course-container">
    <el-card class="card-container">
      <template #header>
        <div class="card-header">
          <span>课程管理</span>
          <el-button type="primary" @click="handleAdd">新增课程</el-button>
        </div>
      </template>

      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="课程名称">
          <el-input v-model="searchForm.courseName" placeholder="请输入课程名称" clearable />
        </el-form-item>
        <el-form-item label="教练">
          <el-select 
            v-model.number="searchForm.coachId" 
            placeholder="请选择教练" 
            clearable 
            style="width: 200px;"
          >
            <el-option
              v-for="coach in coaches"
              :key="coach.id"
              :label="coach.name"
              :value="coach.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select 
            v-model.number="searchForm.status" 
            placeholder="请选择状态" 
            clearable 
            style="width: 150px;"
          >
            <el-option label="报名中" :value="1" />
            <el-option label="进行中" :value="2" />
            <el-option label="已结课" :value="3" />
            <el-option label="已取消" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" border>
        <el-table-column prop="courseName" label="课程名称" width="200" />
        <el-table-column prop="coachId" label="教练ID" width="100" />
        <el-table-column prop="courseType" label="课程类型" width="120" />
        <el-table-column prop="totalHours" label="总课时" width="100" />
        <el-table-column prop="price" label="价格" width="120">
          <template #default="{ row }">
            ￥{{ row.price }}
          </template>
        </el-table-column>
        <el-table-column prop="maxStudents" label="最大学员数" width="120" />
        <el-table-column prop="startDate" label="开课日期" width="120" />
        <el-table-column prop="endDate" label="结课日期" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button
              v-if="row.status === 1"
              type="success"
              size="small"
              @click="handleUpdateStatus(row, 2)"
            >
              开始
            </el-button>
            <el-button
              v-if="row.status === 2"
              type="warning"
              size="small"
              @click="handleUpdateStatus(row, 3)"
            >
              结课
            </el-button>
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
      width="700px"
      @close="resetForm"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="120px">
        <el-form-item label="课程名称" prop="courseName">
          <el-input v-model="form.courseName" />
        </el-form-item>
        <el-form-item label="教练" prop="coachId">
          <el-select v-model="form.coachId" placeholder="请选择教练" style="width: 100%">
            <el-option
              v-for="coach in coaches"
              :key="coach.id"
              :label="coach.name"
              :value="coach.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="课程类型">
          <el-input v-model="form.courseType" placeholder="如：初级、中级、高级" />
        </el-form-item>
        <el-form-item label="总课时" prop="totalHours">
          <el-input-number v-model="form.totalHours" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="价格" prop="price">
          <el-input-number v-model="form.price" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="最大学员数">
          <el-input-number v-model="form.maxStudents" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="开课日期">
          <el-date-picker
            v-model="form.startDate"
            type="date"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="结课日期">
          <el-date-picker
            v-model="form.endDate"
            type="date"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="上课时间">
          <el-input v-model="form.scheduleTime" placeholder="如：每周一、三、五 19:00-20:00" />
        </el-form-item>
        <el-form-item label="课程描述">
          <el-input v-model="form.description" type="textarea" :rows="4" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">报名中</el-radio>
            <el-radio :label="2">进行中</el-radio>
            <el-radio :label="3">已结课</el-radio>
            <el-radio :label="0">已取消</el-radio>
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
import { courseApi, coachApi } from '@/api'

const tableData = ref([])
const coaches = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('新增课程')
const formRef = ref(null)

const searchForm = reactive({
  courseName: '',
  coachId: null,
  status: null
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const form = reactive({
  id: null,
  courseName: '',
  coachId: null,
  courseType: '',
  totalHours: 10,
  price: 0,
  maxStudents: 20,
  startDate: '',
  endDate: '',
  scheduleTime: '',
  description: '',
  status: 1
})

const rules = {
  courseName: [{ required: true, message: '请输入课程名称', trigger: 'blur' }],
  coachId: [{ required: true, message: '请选择教练', trigger: 'change' }],
  totalHours: [{ required: true, message: '请输入总课时', trigger: 'blur' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }]
}

const getStatusText = (status) => {
  const map = { 1: '报名中', 2: '进行中', 3: '已结课', 0: '已取消' }
  return map[status] || '-'
}

const getStatusType = (status) => {
  const map = { 1: 'success', 2: 'warning', 3: 'info', 0: 'danger' }
  return map[status] || ''
}

const loadData = async () => {
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      ...searchForm
    }
    const res = await courseApi.list(params)
    if (res.data) {
      tableData.value = res.data.records
      pagination.total = res.data.total
    }
  } catch (error) {
    ElMessage.error('加载数据失败')
  }
}

const loadCoaches = async () => {
  try {
    const res = await coachApi.all({ status: 1 })
    if (res.data) {
      coaches.value = res.data
    }
  } catch (error) {
    console.error('加载教练列表失败:', error)
  }
}

const resetSearch = () => {
  Object.assign(searchForm, { courseName: '', coachId: null, status: null })
  loadData()
}

const handleAdd = () => {
  dialogTitle.value = '新增课程'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑课程'
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleUpdateStatus = async (row, status) => {
  try {
    await courseApi.updateStatus(row.id, status)
    ElMessage.success('状态更新成功')
    loadData()
  } catch (error) {
    ElMessage.error('状态更新失败')
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该课程吗？', '提示', {
      type: 'warning'
    })
    await courseApi.delete(row.id)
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
    courseName: '',
    coachId: null,
    courseType: '',
    totalHours: 10,
    price: 0,
    maxStudents: 20,
    startDate: '',
    endDate: '',
    scheduleTime: '',
    description: '',
    status: 1
  })
  formRef.value?.resetFields()
}

const handleSubmit = async () => {
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (form.id) {
          await courseApi.update(form)
          ElMessage.success('更新成功')
        } else {
          await courseApi.create(form)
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
  loadCoaches()
})
</script>

<style scoped lang="scss">
.course-container {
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

