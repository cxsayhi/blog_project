// src/index/index.js
import { createRouter, createWebHistory } from 'vue-router'
import LoginView from '../views/LoginView.vue'
import RegisterView from '../views/RegisterView.vue'
import HomeView from '../views/HomeView.vue'
import BlogDetail from '../views/BlogDetail.vue'
import PopularBlogView from '../views/PopularBlogView.vue'
import WriteArticle from '../views/WriteArticle.vue'
import AddTag from '../views/AddTag.vue'
import MyBlog from '../views/MyBlog.vue'
import LikedBlog from '../views/LikedBlog.vue'
import ProfileView from '../views/ProfileView.vue'
import SearchView from '../views/SearchView.vue'
import UserHome from '../views/UserHome.vue'
import FollowingView from '../views/FollowingView.vue'
import MyDraft from '../views/MyDraft.vue'
import DraftDetail from '../views/DraftDetail.vue'
import AdminHomeView from '../views/AdminHomeView.vue'
import TestJWT from '../views/TestJWT.vue'
import AdminAllBlogs from '../views/AdminAllBlogs.vue'
import CreatorCenter from '../views/CreatorCenter.vue'

const routes = [
    // 添加一个根路径重定向
    { path: '/', redirect: '/home' }, // 当访问根路径时，重定向到 /home
    { path: '/login', component: LoginView },
    { path: '/register', component: RegisterView },
    { path: '/home', component: HomeView, meta: { requiresAuth: true } },
    { path: '/blog/:id', component: BlogDetail, name: 'BlogDetail', meta: { requiresAuth: true }  },
    { path: '/popularBlog', component: PopularBlogView, name: 'PopularBlog', meta: { requiresAuth: true } },
    { path: '/write', component: WriteArticle, name: 'WriteArticle', meta: { requiresAuth: true } },
    { path: '/addTag', component: AddTag, name: 'AddTag', meta: { requiresAuth: true } },
    { path: '/myBlog', component: MyBlog, name: 'MyBlog', meta: { requiresAuth: true } },
    { path: '/likedBlog', component: LikedBlog, name: 'LikedBlog', meta: { requiresAuth: true } },
    { path: '/profile', component: ProfileView, name: 'Profile', meta: { requiresAuth: true } },
    { path: '/creator-center', component: CreatorCenter, name: 'CreatorCenter', meta: { requiresAuth: true } },
    { path: '/search', component: SearchView, name: 'Search', meta: { requiresAuth: true } },
    { path: '/user/:id', component: UserHome, name: 'UserHome', meta: { requiresAuth: true } },
    { path: '/following', component: FollowingView, name: 'Following', meta: { requiresAuth: true } },
    { path: '/myDraft', component: MyDraft, name: 'MyDraft', meta: { requiresAuth: true } },
    { path: '/draft/:id', component: DraftDetail, name: 'DraftDetail', meta: { requiresAuth: true } },
    { path: '/admin', component: AdminHomeView, name: 'AdminHome', meta: { requiresAuth: true, requiresAdmin: true } },
    { path: '/test-jwt', component: TestJWT, name: 'TestJWT' },
    { path: '/admin/blogs', component: AdminAllBlogs, name: 'AdminAllBlogs', meta: { requiresAuth: true, requiresAdmin: true } }
]

const index = createRouter({
    history: createWebHistory(),
    routes
})

// 导入JWT工具函数
import { getCurrentUserRole, isTokenExpired } from '../utils/jwt'

// 路由守卫：检查是否需要身份验证和权限
index.beforeEach((to, from, next) => {
    const token = localStorage.getItem('token')
    console.log('路由守卫 - 目标路径:', to.path)
    console.log('路由守卫 - 令牌存在:', !!token)

    // 检查是否需要身份验证
    if (to.meta.requiresAuth && (!token || isTokenExpired(token)) && to.path !== '/login') {
        // 清除过期的token
        if (token && isTokenExpired(token)) {
            localStorage.removeItem('token')
        }
        console.log('路由守卫 - 重定向到登录页面')
        next('/login')  // 如果没有 token 或 token 过期，跳转到登录页面
        return
    }

    // 检查是否需要管理员权限
    if (to.meta.requiresAdmin && token) {
        const userRole = getCurrentUserRole()
        console.log('路由守卫 - 检查管理员权限，用户角色:', userRole)
        if (userRole !== 2) {
            // 非管理员用户访问管理员页面，跳转到首页
            console.log('路由守卫 - 非管理员用户，重定向到首页')
            next('/home')
            return
        }
        console.log('路由守卫 - 管理员权限验证通过')
    }

    next()  // 放行
})

export default index
