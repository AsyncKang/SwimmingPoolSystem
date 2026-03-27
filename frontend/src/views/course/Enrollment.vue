<template>
  <div class="enrollment-container">
    <el-card class="card-container">
      <template #header>
        <span>课程报名管理</span>
      </template>

      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="课程">
          <el-select 
            v-model.number="searchForm.courseId" 
            placeholder="请选择课程" 
            clearable 
            style="width: 200px;"
          >
            <el-option
              v-for="course in courses"
              :key="course.id"
              :label="course.courseName"
              :value="course.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="会员编号">
          <el-input 
            v-model="searchForm.memberNo" 
            placeholder="请输入会员编号" 
            clearable 
            style="width: 200px;"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select 
            v-model.number="searchForm.status" 
            placeholder="请选择状态" 
            clearable 
            style="width: 150px;"
          >
            <el-option label="已报名" :value="1" />
            <el-option label="已完成" :value="2" />
            <el-option label="已退课" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
          <el-button type="success" @click="handleEnroll">新增报名</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" border>
        <el-table-column prop="courseId" label="课程ID" width="100" />
        <el-table-column prop="memberNo" label="会员编号" width="150" />
        <el-table-column prop="memberName" label="会员姓名" width="120" />
        <el-table-column prop="enrollmentTime" label="报名时间" width="180" />
        <el-table-column prop="paymentAmount" label="支付金额" width="120">
          <template #default="{ row }">
            ￥{{ row.paymentAmount }}
          </template>
        </el-table-column>
        <el-table-column prop="paymentMethod" label="支付方式" width="120">
          <template #default="{ row }">
            {{ getPaymentMethodText(row.paymentMethod) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 1"
              type="warning"
              size="small"
              @click="handleCancel(row)"
            >
              退课
            </el-button>
            <el-button
              type="primary"
              size="small"
              @click="handleViewAttendance(row)"
            >
              查看考勤
            </el-button>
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

    <!-- 报名对话框 -->
    <el-dialog v-model="enrollDialogVisible" title="课程报名" width="500px">
      <el-form :model="enrollForm" :rules="enrollRules" ref="enrollFormRef" label-width="120px">
        <el-form-item label="课程" prop="courseId">
          <el-select v-model="enrollForm.courseId" placeholder="请选择课程" style="width: 100%">
            <el-option
              v-for="course in courses"
              :key="course.id"
              :label="course.courseName"
              :value="course.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="会员编号" prop="memberNo">
          <el-input 
            v-model="memberSearchText" 
            placeholder="输入会员编号、手机号或姓名" 
            @blur="handleMemberSearch"
            @keyup.enter="handleMemberSearch"
            clearable
            :loading="memberSearchLoading"
            style="width: 100%"
          >
            <template #append>
              <el-button @click="handleMemberSearch" :loading="memberSearchLoading">搜索</el-button>
            </template>
          </el-input>
          <div v-if="selectedMember" style="margin-top: 10px; padding: 10px; background: #f5f7fa; border-radius: 4px;">
            <div>已选择会员：{{ selectedMember.name }}（{{ selectedMember.memberNo }}）</div>
            <div>手机号：{{ selectedMember.phone }}</div>
            <el-button type="text" size="small" @click="clearMember">清除</el-button>
          </div>
        </el-form-item>
        <el-form-item label="支付方式" prop="paymentMethod">
          <el-radio-group v-model="enrollForm.paymentMethod">
            <el-radio :label="1">现金</el-radio>
            <el-radio :label="2">微信</el-radio>
            <el-radio :label="3">支付宝</el-radio>
            <el-radio :label="4">银行卡</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="enrollDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleEnrollSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 考勤记录对话框 -->
    <el-dialog v-model="attendanceDialogVisible" title="考勤记录" width="800px">
      <el-table :data="attendanceData" border>
        <el-table-column prop="attendanceDate" label="日期" width="120" />
        <el-table-column prop="attendanceTime" label="签到时间" width="180" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getAttendanceStatusType(row.status)">
              {{ getAttendanceStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 0"
              type="success"
              size="small"
              @click="handleSignIn(row)"
            >
              签到
            </el-button>
            <el-button
              type="primary"
              size="small"
              @click="handleUpdateAttendance(row)"
            >
              修改
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { courseEnrollmentApi, courseApi, courseAttendanceApi, memberApi } from '@/api'

const tableData = ref([])
const courses = ref([])
const attendanceData = ref([])
const enrollDialogVisible = ref(false)
const attendanceDialogVisible = ref(false)
const enrollFormRef = ref(null)
const memberSearchText = ref('')
const memberSearchLoading = ref(false)
const selectedMember = ref(null)
let currentEnrollmentId = null

const searchForm = reactive({
  courseId: null,
  memberNo: '',
  status: null
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const enrollForm = reactive({
  courseId: null,
  memberNo: '',
  paymentMethod: 1
})

const enrollRules = {
  courseId: [{ required: true, message: '请选择课程', trigger: 'change' }],
  memberNo: [{ required: true, message: '请选择会员', trigger: 'blur' }],
  paymentMethod: [{ required: true, message: '请选择支付方式', trigger: 'change' }]
}

const getPaymentMethodText = (method) => {
  const map = { 1: '现金', 2: '微信', 3: '支付宝', 4: '银行卡' }
  return map[method] || '-'
}

const getStatusText = (status) => {
  const map = { 1: '已报名', 2: '已完成', 0: '已退课' }
  return map[status] || '-'
}

const getStatusType = (status) => {
  const map = { 1: 'success', 2: 'info', 0: 'danger' }
  return map[status] || ''
}

const getAttendanceStatusText = (status) => {
  const map = { 0: '未签到', 1: '已签到', 2: '请假', 3: '缺勤' }
  return map[status] || '-'
}

const getAttendanceStatusType = (status) => {
  const map = { 0: 'info', 1: 'success', 2: 'warning', 3: 'danger' }
  return map[status] || ''
}

const loadData = async () => {
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      ...searchForm
    }
    const res = await courseEnrollmentApi.list(params)
    if (res.data) {
      tableData.value = res.data.records
      pagination.total = res.data.total
    }
  } catch (error) {
    ElMessage.error('加载数据失败')
  }
}

const loadCourses = async () => {
  try {
    const res = await courseApi.all({ status: 1 })
    if (res.data) {
      courses.value = res.data
    }
  } catch (error) {
    console.error('加载课程列表失败:', error)
  }
}

const resetSearch = () => {
  Object.assign(searchForm, { courseId: null, memberNo: '', status: null })
  loadData()
}

const handleEnroll = () => {
  Object.assign(enrollForm, {
    courseId: null,
    memberNo: '',
    paymentMethod: 1
  })
  memberSearchText.value = ''
  selectedMember.value = null
  enrollDialogVisible.value = true
}

const handleMemberSearch = async () => {
  if (!memberSearchText.value || !memberSearchText.value.trim()) {
    clearMember()
    return
  }
  
  memberSearchLoading.value = true
  try {
    const res = await memberApi.searchMember(memberSearchText.value.trim())
    if (res.data) {
      selectedMember.value = res.data
      enrollForm.memberNo = res.data.memberNo
    }
  } catch (error) {
    ElMessage.error(error.message || '未找到会员')
    clearMember()
  } finally {
    memberSearchLoading.value = false
  }
}

const clearMember = () => {
  selectedMember.value = null
  memberSearchText.value = ''
  enrollForm.memberNo = ''
}

const handleEnrollSubmit = async () => {
  if (!selectedMember.value) {
    ElMessage.warning('请先搜索并选择会员')
    return
  }
  
  await enrollFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        await courseEnrollmentApi.enroll(
          enrollForm.courseId,
          enrollForm.memberNo,
          enrollForm.paymentMethod
        )
        ElMessage.success('报名成功')
        enrollDialogVisible.value = false
        loadData()
      } catch (error) {
        ElMessage.error(error.message || '报名失败')
      }
    }
  })
}

const handleCancel = async (row) => {
  try {
    await ElMessageBox.confirm('确定要退课吗？', '提示', {
      type: 'warning'
    })
    await courseEnrollmentApi.cancel(row.id)
    ElMessage.success('退课成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('退课失败')
    }
  }
}

const handleViewAttendance = async (row) => {
  currentEnrollmentId = row.id
  try {
    const res = await courseAttendanceApi.getByEnrollment(row.id)
    if (res.data) {
      attendanceData.value = res.data
    }
    attendanceDialogVisible.value = true
  } catch (error) {
    ElMessage.error('加载考勤记录失败')
  }
}

const handleSignIn = async (row) => {
  try {
    const enrollment = tableData.value.find(e => e.id === currentEnrollmentId)
    // 通过会员编号查找会员ID
    if (!enrollment.memberNo) {
      ElMessage.error('会员编号不存在')
      return
    }
    const memberRes = await memberApi.searchMember(enrollment.memberNo)
    if (!memberRes.data) {
      ElMessage.error('会员不存在')
      return
    }
    await courseAttendanceApi.signIn(currentEnrollmentId, memberRes.data.id)
    ElMessage.success('签到成功')
    handleViewAttendance({ id: currentEnrollmentId })
  } catch (error) {
    ElMessage.error(error.message || '签到失败')
  }
}

const handleUpdateAttendance = async (row) => {
  // 这里可以打开一个对话框来修改考勤状态
  ElMessage.info('修改考勤功能待实现')
}

onMounted(() => {
  loadData()
  loadCourses()
})
</script>

<style scoped lang="scss">
.enrollment-container {
  .search-form {
    margin-bottom: 20px;
  }
}
</style>

