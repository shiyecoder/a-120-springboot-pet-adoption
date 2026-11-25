import { createRouter, createWebHistory } from 'vue-router'
import { getUser } from '../utils/auth'

const routes = [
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
    path: '/',
    component: () => import('../layout/Layout.vue'),
    redirect: '/home',
    meta: { requiresAdmin: true },
    children: [
      { path: 'home', name: 'AdminHome', component: () => import('../views/Home.vue'), meta: { title: '首页' } },
      { path: 'pet', name: 'PetList', component: () => import('../views/pet/PetList.vue'), meta: { title: '宠物管理' } },
      { path: 'pet/browse', name: 'AdminPetBrowse', component: () => import('../views/pet/PetBrowse.vue'), meta: { title: '宠物浏览' } },
      { path: 'adoption', name: 'AdoptionList', component: () => import('../views/adoption/AdoptionList.vue'), meta: { title: '领养审核' } },
      { path: 'adoption/my', name: 'AdminMyAdoption', component: () => import('../views/adoption/MyAdoption.vue'), meta: { title: '我的领养' } },
      { path: 'lostpet', name: 'AdminLostPet', component: () => import('../views/info/LostPetList.vue'), meta: { title: '寻宠管理' } },
      { path: 'dynamic', name: 'AdminDynamic', component: () => import('../views/info/DynamicList.vue'), meta: { title: '动态管理' } },
      { path: 'article', name: 'AdminArticle', component: () => import('../views/info/ArticleList.vue'), meta: { title: '科普文章' } },
      { path: 'comment', name: 'CommentList', component: () => import('../views/info/CommentList.vue'), meta: { title: '评论管理' } },
      { path: 'user', name: 'UserList', component: () => import('../views/system/UserList.vue'), meta: { title: '用户管理' } },
      { path: 'role', name: 'RoleList', component: () => import('../views/system/RoleList.vue'), meta: { title: '角色管理' } },
      { path: 'menu', name: 'MenuList', component: () => import('../views/system/MenuList.vue'), meta: { title: '菜单管理' } },
      { path: 'profile', name: 'AdminProfile', component: () => import('../views/Profile.vue'), meta: { title: '个人信息' } },
      { path: 'favorite', name: 'AdminFavorite', component: () => import('../views/Favorite.vue'), meta: { title: '我的收藏' } }
    ]
  },
  {
    path: '/u',
    component: () => import('../layout/UserLayout.vue'),
    redirect: '/u/home',
    meta: { requiresUser: true },
    children: [
      { path: 'home', name: 'UserHome', component: () => import('../views/UserHome.vue'), meta: { title: '首页' } },
      { path: 'pet/browse', name: 'PetBrowse', component: () => import('../views/pet/PetBrowse.vue'), meta: { title: '宠物浏览' } },
      { path: 'article', name: 'ArticleList', component: () => import('../views/info/ArticleList.vue'), meta: { title: '科普文章' } },
      { path: 'dynamic', name: 'DynamicList', component: () => import('../views/info/DynamicList.vue'), meta: { title: '宠物动态' } },
      { path: 'lostpet', name: 'LostPetList', component: () => import('../views/info/LostPetList.vue'), meta: { title: '寻宠信息' } },
      { path: 'adoption/my', name: 'MyAdoption', component: () => import('../views/adoption/MyAdoption.vue'), meta: { title: '我的领养' } },
      { path: 'profile', name: 'Profile', component: () => import('../views/Profile.vue'), meta: { title: '个人中心' } },
      { path: 'favorite', name: 'Favorite', component: () => import('../views/Favorite.vue'), meta: { title: '我的收藏' } }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

const userRouteMap = {
  '/home': '/u/home',
  '/pet/browse': '/u/pet/browse',
  '/article': '/u/article',
  '/dynamic': '/u/dynamic',
  '/lostpet': '/u/lostpet',
  '/adoption/my': '/u/adoption/my',
  '/profile': '/u/profile',
  '/favorite': '/u/favorite'
}

router.beforeEach((to, from, next) => {
  if (to.path === '/login' || to.path === '/register') {
    next()
    return
  }

  const user = getUser()
  if (!user) {
    next('/login')
    return
  }

  const isAdmin = user.roleId === 1

  if (to.path === '/') {
    next(isAdmin ? '/home' : '/u/home')
    return
  }

  if (!isAdmin && !to.path.startsWith('/u')) {
    const mapped = userRouteMap[to.path]
    if (mapped) {
      next(mapped)
      return
    }
    next('/u/home')
    return
  }

  next()
})

export default router
