import { createRouter, createWebHashHistory, type RouteRecordRaw } from 'vue-router'

const routes: RouteRecordRaw[] = [
    { path: '/', redirect: '/home' },
    {
        path: '/home',
        name: 'home',
        component: () => import('@/views/HomeView.vue'),
    },
    {
        path: '/medication',
        name: 'medication',
        component: () => import('@/views/MedicationView.vue'),
    },
    {
        path: '/indicators',
        name: 'indicators',
        component: () => import('@/views/IndicatorView.vue'),
    },
    {
        path: '/appointments',
        name: 'appointments',
        component: () => import('@/views/AppointmentView.vue'),
    },
    {
        path: '/profile',
        name: 'profile',
        component: () => import('@/views/ProfileView.vue'),
    },
    {
        path: '/settings',
        name: 'settings',
        component: () => import('@/views/SettingsView.vue'),
    },
]

const router = createRouter({
    // 用 hash 模式，无后端部署最稳。
    history: createWebHashHistory(import.meta.env.BASE_URL),
    routes,
    scrollBehavior: () => ({ top: 0 }),
})

export default router
