<template>
  <el-container class="layout-container">
    <el-aside width="200px" class="sidebar">
      <div class="logo">
        <h2>游泳馆管理系统</h2>
      </div>
      <el-menu
        :default-active="activeMenu"
        router
        class="sidebar-menu"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
      >
        <el-menu-item index="/dashboard">
          <el-icon><HomeFilled /></el-icon>
          <span>首页</span>
        </el-menu-item>
        <el-menu-item index="/member">
          <el-icon><User /></el-icon>
          <span>会员管理</span>
        </el-menu-item>
        <el-sub-menu index="ticket">
          <template #title>
            <el-icon><Ticket /></el-icon>
            <span>票务管理</span>
          </template>
          <el-menu-item index="/ticket-type">票务类型</el-menu-item>
          <el-menu-item index="/ticket-sale">票务销售</el-menu-item>
          <el-menu-item index="/promotion">促销活动</el-menu-item>
        </el-sub-menu>
        <el-menu-item index="/entry">
          <el-icon><Key /></el-icon>
          <span>入场核销</span>
        </el-menu-item>
        <el-menu-item index="/locker">
          <el-icon><Box /></el-icon>
          <span>储物柜管理</span>
        </el-menu-item>
        <el-sub-menu index="course">
          <template #title>
            <el-icon><Reading /></el-icon>
            <span>课程管理</span>
          </template>
          <el-menu-item index="/coach">教练管理</el-menu-item>
          <el-menu-item index="/course">课程管理</el-menu-item>
          <el-menu-item index="/course-enrollment">课程报名</el-menu-item>
        </el-sub-menu>
        <el-menu-item index="/statistics">
          <el-icon><DataAnalysis /></el-icon>
          <span>经营分析</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-icon><UserFilled /></el-icon>
              管理员
              <el-icon class="el-icon--right"><arrow-down /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()

const activeMenu = computed(() => route.path)

const handleCommand = (command) => {
  if (command === 'logout') {
    localStorage.removeItem('token')
    router.push('/login')
  }
}
</script>

<style scoped lang="scss">
.layout-container {
  height: 100vh;
}

.sidebar {
  background-color: #304156;
  .logo {
    height: 60px;
    line-height: 60px;
    text-align: center;
    color: #fff;
    h2 {
      font-size: 18px;
      margin: 0;
    }
  }
  .sidebar-menu {
    border-right: none;
  }
}

.header {
  background-color: #fff;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  padding: 0 20px;
  .header-right {
    .user-info {
      cursor: pointer;
      display: flex;
      align-items: center;
      gap: 5px;
    }
  }
}

.main-content {
  background-color: #f0f2f5;
  padding: 20px;
}
</style>

