import { createRouter, createWebHistory } from 'vue-router'
import { getToken } from '../utils/auth'

const routes = [
  {
    path: '/login',
    name: 'login',
    component: () => import('../views/Login.vue'),
    meta: { title: '登录', public: true }
  },
  {
    path: '/',
    component: () => import('../layout/Index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'dashboard',
        component: () => import('../views/Stat.vue'),
        meta: { title: '首页概览', icon: 'DataAnalysis' }
      },
      {
        path: 'books',
        name: 'books',
        component: () => import('../views/BookList.vue'),
        meta: { title: '图书管理', icon: 'Reading' }
      },
      {
        path: 'categories',
        name: 'categories',
        component: () => import('../views/CategoryList.vue'),
        meta: { title: '分类管理', icon: 'Collection' }
      },
      {
        path: 'borrow',
        name: 'borrow',
        component: () => import('../views/BorrowList.vue'),
        meta: { title: '借阅管理', icon: 'Tickets' }
      },
      {
        path: 'fines',
        name: 'fines',
        component: () => import('../views/FineList.vue'),
        meta: { title: '逾期与罚金', icon: 'Money' }
      },
      {
        path: 'readers',
        name: 'readers',
        component: () => import('../views/ReaderList.vue'),
        meta: { title: '读者与账号', icon: 'User' }
      },
      {
        path: 'dicts',
        name: 'dicts',
        component: () => import('../views/DictList.vue'),
        meta: { title: '数据字典', icon: 'SetUp' }
      },
      {
        path: 'logs',
        name: 'logs',
        component: () => import('../views/LogList.vue'),
        meta: { title: '操作日志', icon: 'Document' }
      }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/dashboard' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  document.title = to.meta.title ? `${to.meta.title} - 校园图书借阅管理系统` : '校园图书借阅管理系统'
  if (!to.meta.public && !getToken()) {
    return { path: '/login' }
  }
  if (to.path === '/login' && getToken()) {
    return { path: '/dashboard' }
  }
  return true
})

export default router
