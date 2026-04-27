import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import Login from '@/views/LoginPage.vue'
import ArticleList from '@/views/ArticleList.vue'
import MyArticles from '@/views/MyArticles.vue'
import ArticlePublish from '@/views/ArticlePublish.vue'
import Detail from '@/views/Detail.vue'
import Profile from '@/views/Profile.vue'
import Dashboard from '@/views/Dashboard.vue'
import MyFavorites from '@/views/MyFavorites.vue'
import AdminLayout from '@/layouts/AdminLayout.vue'
import MessageList from '@/views/MessageList.vue'
import ChatDetail from '@/views/ChatDetail.vue'



const routes = [
    { path: '/login', component: Login },
    { path: '/', component: ArticleList },
    { path: '/article/:id', component: Detail, props: true },
    {
        path: '/my',
        component: () => import('@/layouts/MainLayout.vue'),
        meta: { requiresAuth: true },
        children: [
            { path: 'articles', component: MyArticles },
            { path: 'publish', component: ArticlePublish },
            { path: 'profile', component: Profile },
            { path: 'dashboard', component: Dashboard },
            { path: 'favorites', component: MyFavorites },
            { path: 'messages', component: MessageList },
            { path: 'messages/chat/:id', component: ChatDetail },
            { path: '', redirect: '/my/articles' },
            {
                path: 'articles/edit/:id',
                component: () => import('@/views/ArticleEdit.vue'),
                meta: { requiresAuth: true }
            },
            {
                path: 'following',
                name: 'Following',
                component: () => import('@/views/FollowList.vue'),
                meta: { requiresAuth: true }
            },
            {
                path: 'followers',
                name: 'Followers',
                component: () => import('@/views/FollowList.vue'),
                meta: { requiresAuth: true }
            }
        ]
    },
    {
        path: '/admin',
        component: AdminLayout,   // 使用侧边栏布局
        meta: { requiresAuth: true, requiresAdmin: true },
        children: [
            { path: 'users', component: () => import('@/views/admin/AdminUsers.vue') },
            { path: 'articles', component: () => import('@/views/admin/AdminArticles.vue') },
            { path: 'comments', component: () => import('@/views/admin/AdminComments.vue') },
            { path: '', redirect: '/admin/users' },
            { path: 'dashboard', component: () => import('@/views/admin/AdminDashboard.vue') },
        ]
    },
]

const router = createRouter({ history: createWebHistory(), routes })

// 路由守卫：仅保护需要认证的路由
router.beforeEach((to, from, next) => {
    const authStore = useAuthStore()
    if (to.meta.requiresAuth && !authStore.token) {
        next('/login')
    } else if (to.meta.requiresAdmin && !authStore.isAdmin) {
        next('/')   // 非管理员跳转到首页
    } else {
        next()
    }
})

export default router