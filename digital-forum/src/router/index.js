import { createRouter, createWebHistory } from 'vue-router'
import Home from '../views/Home.vue'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: Home
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue')
  },
  {
    path: '/create',
    name: 'CreatePost',
    component: () => import('../views/CreatePost.vue')
  },
  {
    path: '/edit/:id',
    name: 'EditPost',
    component: () => import('../views/EditPost.vue')
  },
  {
    path: '/post/:id',
    name: 'PostDetail',
    component: () => import('../views/PostDetail.vue')
  },
  {
    path: '/category/:id',
    name: 'Category',
    component: () => import('../views/Category.vue')
  },
  {
    path: '/search',
    name: 'Search',
    component: () => import('../views/Search.vue')
  },
  {
    path: '/user',
    name: 'UserCenter',
    component: () => import('../views/UserCenter.vue')
  },
  {
    path: '/user/:id',
    name: 'UserProfile',
    component: () => import('../views/UserProfile.vue')
  },
  {
    path: '/my-posts',
    name: 'MyPosts',
    component: () => import('../views/UserCenter.vue')
  },
  {
    path: '/messages',
    name: 'Messages',
    component: () => import('../views/Messages.vue')
  },
  {
    path: '/messages/:userId',
    name: 'MessagesWithUser',
    component: () => import('../views/Messages.vue')
  },
  {
    path: '/device/:category/:brand/:model',
    name: 'DeviceBoard',
    component: () => import('../views/DeviceBoard.vue')
  },
  {
    path: '/feed',
    name: 'FollowFeed',
    component: () => import('../views/FollowFeed.vue')
  },
  {
    path: '/notifications',
    name: 'Notifications',
    component: () => import('../views/Notifications.vue')
  },
  {
    path: '/devices',
    name: 'DeviceBrowser',
    component: () => import('../views/DeviceBrowser.vue')
  },
  {
    path: '/compare',
    name: 'DeviceCompare',
    component: () => import('../views/DeviceCompare.vue')
  },
  {
    path: '/leaderboard',
    name: 'RatingLeaderboard',
    component: () => import('../views/RatingLeaderboard.vue')
  },
  {
    path: '/admin',
    component: () => import('../views/admin/AdminLayout.vue'),
    children: [
      { path: '', name: 'Dashboard', component: () => import('../views/admin/Dashboard.vue') },
      { path: 'logs', name: 'AccessLogs', component: () => import('../views/admin/AccessLogs.vue') },
      { path: 'devices', name: 'DeviceManager', component: () => import('../views/admin/DeviceManager.vue') },
      { path: 'users', name: 'UserManager', component: () => import('../views/admin/UserManager.vue') },
      { path: 'posts', name: 'PostManager', component: () => import('../views/admin/PostManager.vue') },
      { path: 'comments', name: 'CommentManager', component: () => import('../views/admin/CommentManager.vue') },
      { path: 'reports', name: 'ReportManager', component: () => import('../views/admin/ReportManager.vue') },
      { path: 'announcements', name: 'AnnouncementManager', component: () => import('../views/admin/AnnouncementManager.vue') }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(process.env.BASE_URL),
  routes
})

router.beforeEach((to) => {
  if (to.path.startsWith('/admin')) {
    const user = localStorage.getItem('user')
    if (!user || JSON.parse(user).username !== 'admin') {
      return '/login'
    }
  }
})

export default router