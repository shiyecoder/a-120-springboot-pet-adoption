import { defineStore } from 'pinia'
import { getUser, setUser, removeUser } from '../utils/auth'

export const useUserStore = defineStore('user', {
  state: () => ({
    userInfo: getUser(),
    menus: []
  }),
  getters: {
    isAdmin: (state) => state.userInfo?.roleId === 1,
    userId: (state) => state.userInfo?.id,
    avatar: (state) => state.userInfo?.avatar
  },
  actions: {
    setUserInfo(user) {
      this.userInfo = user
      setUser(user)
    },
    setMenus(menus) {
      this.menus = menus
    },
    logout() {
      this.userInfo = null
      this.menus = []
      removeUser()
    },
    updateAvatar(avatar) {
      if (this.userInfo) {
        this.userInfo.avatar = avatar
        setUser(this.userInfo)
      }
    }
  }
})
