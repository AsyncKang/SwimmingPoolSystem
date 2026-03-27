import { createRouter, createWebHistory } from 'vue-router'
import Layout from '@/views/Layout.vue'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '首页', icon: 'HomeFilled' }
      },
      {
        path: 'member',
        name: 'Member',
        component: () => import('@/views/member/Index.vue'),
        meta: { title: '会员管理', icon: 'User' }
      },
      {
        path: 'ticket-type',
        name: 'TicketType',
        component: () => import('@/views/ticket/Type.vue'),
        meta: { title: '票务类型', icon: 'Ticket' }
      },
      {
        path: 'ticket-sale',
        name: 'TicketSale',
        component: () => import('@/views/ticket/Sale.vue'),
        meta: { title: '票务销售', icon: 'ShoppingCart' }
      },
      {
        path: 'promotion',
        name: 'Promotion',
        component: () => import('@/views/ticket/Promotion.vue'),
        meta: { title: '促销活动', icon: 'Discount' }
      },
      {
        path: 'entry',
        name: 'Entry',
        component: () => import('@/views/entry/Index.vue'),
        meta: { title: '入场核销', icon: 'Key' }
      },
      {
        path: 'locker',
        name: 'Locker',
        component: () => import('@/views/locker/Index.vue'),
        meta: { title: '储物柜管理', icon: 'Box' }
      },
      {
        path: 'coach',
        name: 'Coach',
        component: () => import('@/views/course/Coach.vue'),
        meta: { title: '教练管理', icon: 'UserFilled' }
      },
      {
        path: 'course',
        name: 'Course',
        component: () => import('@/views/course/Index.vue'),
        meta: { title: '课程管理', icon: 'Reading' }
      },
      {
        path: 'course-enrollment',
        name: 'CourseEnrollment',
        component: () => import('@/views/course/Enrollment.vue'),
        meta: { title: '课程报名', icon: 'EditPen' }
      },
      {
        path: 'statistics',
        name: 'Statistics',
        component: () => import('@/views/statistics/Index.vue'),
        meta: { title: '经营分析', icon: 'DataAnalysis' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.path === '/login') {
    next()
  } else if (!token) {
    next('/login')
  } else {
    next()
  }
})

export default router

