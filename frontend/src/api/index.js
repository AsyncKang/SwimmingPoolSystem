import request from '@/utils/request'

// 认证
export const authApi = {
  login: (data) => request.post('/auth/login', data),
  logout: () => request.post('/auth/logout')
}

// 会员管理
export const memberApi = {
  list: (params) => request.get('/member/page', { params }),
  detail: (id) => request.get(`/member/${id}`),
  detailWithCards: (id) => request.get(`/member/${id}/detail`),
  create: (data) => request.post('/member', data),
  update: (data) => request.put('/member', data),
  delete: (id) => request.delete(`/member/${id}`),
  getByPhone: (phone) => request.get(`/member/by-phone/${phone}`),
  search: (keyword) => request.get('/member/search', { params: { keyword } })
}

// 票务类型
export const ticketTypeApi = {
  list: (params) => request.get('/ticket-type/page', { params }),
  all: () => request.get('/ticket-type/list'),
  detail: (id) => request.get(`/ticket-type/${id}`),
  create: (data) => request.post('/ticket-type', data),
  update: (data) => request.put('/ticket-type', data),
  delete: (id) => request.delete(`/ticket-type/${id}`)
}

// 票务销售
export const ticketSaleApi = {
  list: (params) => request.get('/ticket-sale/page', { params }),
  detail: (id) => request.get(`/ticket-sale/${id}`),
  create: (data) => request.post('/ticket-sale', data)
}

// 促销活动
export const promotionApi = {
  list: (params) => request.get('/promotion/page', { params }),
  all: () => request.get('/promotion/list'),
  detail: (id) => request.get(`/promotion/${id}`),
  create: (data) => request.post('/promotion', data),
  update: (data) => request.put('/promotion', data),
  delete: (id) => request.delete(`/promotion/${id}`)
}

// 入场记录
export const entryRecordApi = {
  list: (params) => request.get('/entry-record/page', { params }),
  entry: (data) => request.post('/entry-record/entry', data),
  exit: (id) => request.post(`/entry-record/exit/${id}`),
  currentCount: () => request.get('/entry-record/current-count')
}

// 储物柜
export const lockerApi = {
  list: (params) => request.get('/locker/page', { params }),
  all: (params) => request.get('/locker/list', { params }),
  available: (area) => request.get('/locker/available', { params: { area } }),
  detail: (id) => request.get(`/locker/${id}`),
  create: (data) => request.post('/locker', data),
  assign: (data) => request.post('/locker/assign', data),
  release: (id) => request.post(`/locker/release/${id}`),
  open: (bindCode) => request.post('/locker/open', null, { params: { bindCode } }),
  update: (data) => request.put('/locker', data),
  delete: (id) => request.delete(`/locker/${id}`)
}

// 课程管理
export const courseApi = {
  list: (params) => request.get('/course/page', { params }),
  all: (params) => request.get('/course/list', { params }),
  detail: (id) => request.get(`/course/${id}`),
  create: (data) => request.post('/course', data),
  update: (data) => request.put('/course', data),
  updateStatus: (id, status) => request.put(`/course/status/${id}`, null, { params: { status } }),
  delete: (id) => request.delete(`/course/${id}`)
}

// 课程报名
export const courseEnrollmentApi = {
  list: (params) => request.get('/course-enrollment/page', { params }),
  enroll: (courseId, memberNo, paymentMethod) => 
    request.post('/course-enrollment/enroll', null, { params: { courseId, memberNo, paymentMethod } }),
  cancel: (id) => request.post(`/course-enrollment/cancel/${id}`),
  getByCourse: (courseId) => request.get(`/course-enrollment/by-course/${courseId}`),
  getByMember: (memberId) => request.get(`/course-enrollment/by-member/${memberId}`)
}

// 课时记录
export const courseAttendanceApi = {
  list: (params) => request.get('/course-attendance/page', { params }),
  signIn: (enrollmentId, memberId) => 
    request.post('/course-attendance/sign-in', null, { params: { enrollmentId, memberId } }),
  updateStatus: (id, status, remark) => 
    request.put(`/course-attendance/status/${id}`, null, { params: { status, remark } }),
  getByEnrollment: (enrollmentId) => request.get(`/course-attendance/by-enrollment/${enrollmentId}`),
  getByCourse: (courseId) => request.get(`/course-attendance/by-course/${courseId}`)
}

// 教练管理
export const coachApi = {
  list: (params) => request.get('/coach/page', { params }),
  all: (params) => request.get('/coach/list', { params }),
  detail: (id) => request.get(`/coach/${id}`),
  create: (data) => request.post('/coach', data),
  update: (data) => request.put('/coach', data),
  delete: (id) => request.delete(`/coach/${id}`)
}

// 数据分析
export const statisticsApi = {
  dashboard: () => request.get('/statistics/dashboard'),
  daily: (startDate, endDate) => request.get('/statistics/daily', { params: { startDate, endDate } }),
  monthly: (startDate, endDate) => request.get('/statistics/monthly', { params: { startDate, endDate } }),
  yearly: (startDate, endDate) => request.get('/statistics/yearly', { params: { startDate, endDate } }),
  generateDaily: (date) => request.post('/statistics/generate-daily', null, { params: { date } })
}

