import { createRouter, createWebHistory } from 'vue-router'

// 登录 & 主页
import Login from '@/pages/Login.vue'
import HomePage from '@/pages/HomePage.vue'
import { useAuthStore } from '@/utils/auth'
import defaultPage from '@/pages/default.vue'
import Layout from '@/pages/Layout/Layout.vue'
import Main from '@/pages/views/Main.vue'
const routes = [
  { path: '/', redirect: '/login' },  // 默认跳转到登录页
  { path: '/login', name: 'Login', component: Login },
{
  path:'/views',
  name:'views',
  component: Layout,
  meta: { requiresAuth: true }, 
  children: [
    { path: '/main', name: 'Main', component: Main, meta: { requiresAuth: true } },
    { path: '/exam-sessions', name: 'ExamSessions', component: () => import('@/pages/views/ExamSessions.vue'), meta: { requiresAuth: true } },
    { path: '/exam', name: 'Exam', component: () => import('@/pages/views/Exam.vue'), meta: { requiresAuth: true } },
    { path: '/paper-list', name: 'PaperList', component: () => import('@/pages/views/PaperList.vue'), meta: { requiresAuth: true } },
    { path: '/paper-detail/:id', name: 'PaperDetail', component: () => import('@/pages/views/PaperDetail.vue'), meta: { requiresAuth: true } },
    { path: '/mock-exam', name: 'MockExam', component: () => import('@/pages/views/MockExam.vue'), meta: { requiresAuth: true } },
    { path: '/exam-records', name: 'ExamRecords', component: () => import('@/pages/views/ExamRecords.vue'), meta: { requiresAuth: true } },
    { path: '/material-list', name: 'MaterialList', component: () => import('@/pages/views/MaterialList.vue'), meta: { requiresAuth: true } },
    { path: '/material-detail/:id', name: 'MaterialDetail', component: () => import('@/pages/views/MaterialDetail.vue'), meta: { requiresAuth: true } },
    { path: '/user-profile', name: 'UserProfile', component: () => import('@/pages/views/UserProfile.vue'), meta: { requiresAuth: true } }
  ]
},
  {
    path: '/homepage',
    name: 'HomePage', 
    component: HomePage,
    meta: { requiresAuth: true },  // 需要登录
    children: [
      { path: '/homepage/default', name: 'defaultPage', component:defaultPage},
      //用户
      { path: '/user/manage', name: 'UsersManage', component: () => import('@/pages/Users/UsersManage.vue') },
      { path: '/settings/profile', name: 'SettingsProfile', component: () => import('@/pages/Settings/Profile.vue') },
      { path: '/settings/password', name: 'SettingsPassword', component: () => import('@/pages/Settings/ChangePassword.vue') },
      //可视化
      { path: '/view/view', name: 'View', component: () => import('@/pages/view/view.vue') },
      //考试管理
      { path: '/exam/subjects', name: 'Subjects', component: () => import('@/pages/Exam/Subjects/Subjects.vue') },
      { path: '/exam/questions', name: 'Questions', component: () => import('@/pages/Exam/Questions/Questions.vue') },
      { path: '/exam/papers', name: 'Papers', component: () => import('@/pages/Exam/Papers/Papers.vue') },
      { path: '/exam/sessions', name: 'Sessions', component: () => import('@/pages/Exam/Sessions/Sessions.vue') },
      { path: '/exam/paper-question-rel', name: 'PaperQuestionRel', component: () => import('@/pages/Exam/PaperQuestionRel/PaperQuestionRel.vue') },
      { path: '/notice/manage', name: 'SystemNotice', component: () => import('@/pages/Notice/SystemNotice.vue') },
      { path: '/system/notice', name: 'SystemNotice2', component: () => import('@/pages/Notice/SystemNotice.vue') },
      { path: '/material/manage', name: 'ExamMaterial', component: () => import('@/pages/Material/ExamMaterial.vue') },
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})


// **添加全局前置守卫**

router.beforeEach((to, from, next) => {
  const authStore = useAuthStore()
  console.log('🔍 当前路由:', to.path)
  console.log('🛡️ 用户 Token:', authStore.userToken)

  if (to.meta.requiresAuth && !authStore.userToken) {
    console.log('🚨 未登录，跳转至 /login')
    next('/login')
  } else {
    next()
  }
})
export default router
