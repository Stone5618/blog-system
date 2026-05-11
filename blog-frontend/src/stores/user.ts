import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { getToken, setToken, removeToken } from '@/utils/auth'
import request, { post, get, put } from '@/api/request'
import type { User, LoginDTO, RegisterDTO, UpdateUserDTO, ChangePasswordDTO, ApiResponse } from '@/types'

export interface UserInfo {
  id: number
  username: string
  email: string
  avatar?: string
  nickname?: string
  bio?: string
  role: string
  createdAt: string
  updatedAt: string
}

export const useUserStore = defineStore('user', () => {
  const token = ref<string>(getToken() || '')
  const userInfo = ref<UserInfo | null>(null)
  const loading = ref(false)

  const isLoggedIn = computed(() => !!token.value)

  async function login(data: LoginDTO) {
    try {
      loading.value = true
      const response = await post<ApiResponse<{ token: string; user: UserInfo }>>('/auth/login', data)
      
      token.value = response.data.token
      userInfo.value = response.data.user
      setToken(response.data.token)
      
      return { success: true, user: response.data.user }
    } catch (error: any) {
      return {
        success: false,
        message: error.message || '登录失败，请检查用户名和密码',
      }
    } finally {
      loading.value = false
    }
  }

  async function register(data: RegisterDTO) {
    try {
      loading.value = true
      const response = await post<ApiResponse<{ token: string; user: UserInfo }>>('/auth/register', data)
      
      token.value = response.data.token
      userInfo.value = response.data.user
      setToken(response.data.token)
      
      return { success: true, user: response.data.user }
    } catch (error: any) {
      return {
        success: false,
        message: error.message || '注册失败，请稍后重试',
      }
    } finally {
      loading.value = false
    }
  }

  async function logout() {
    try {
      await post('/auth/logout')
    } catch (error) {
      console.error('Logout error:', error)
    } finally {
      token.value = ''
      userInfo.value = null
      removeToken()
    }
  }

  async function getUserInfo() {
    if (!token.value) return null

    try {
      loading.value = true
      const response = await get<ApiResponse<UserInfo>>('/auth/userinfo')
      userInfo.value = response.data
      return response.data
    } catch (error) {
      console.error('Failed to fetch user info:', error)
      logout()
      return null
    } finally {
      loading.value = false
    }
  }

  async function updateUserInfo(data: Partial<UserInfo>) {
    try {
      loading.value = true
      const response = await put<ApiResponse<UserInfo>>('/user/info', data)
      userInfo.value = response.data
      return { success: true, user: response.data }
    } catch (error: any) {
      return {
        success: false,
        message: error.message || '更新失败，请稍后重试',
      }
    } finally {
      loading.value = false
    }
  }

  async function changePassword(data: ChangePasswordDTO) {
    try {
      loading.value = true
      const response = await put<ApiResponse<void>>('/user/password', data)
      return { success: true }
    } catch (error: any) {
      return {
        success: false,
        message: error.message || '修改密码失败，请稍后重试',
      }
    } finally {
      loading.value = false
    }
  }

  function initializeAuth() {
    const storedToken = getToken()
    if (storedToken) {
      token.value = storedToken
      getUserInfo()
    }
  }

  return {
    token,
    userInfo,
    loading,
    isLoggedIn,
    login,
    register,
    logout,
    getUserInfo,
    updateUserInfo,
    changePassword,
    initializeAuth,
  }
})
