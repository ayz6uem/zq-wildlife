import { useState, useEffect, useCallback } from 'react'
import { authApi } from '../services/api'
import type { User } from '../types'

export function useAuth() {
  const [isAuthenticated, setIsAuthenticated] = useState(false)
  const [user, setUser] = useState<User | null>(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    const token = localStorage.getItem('token')
    const userData = localStorage.getItem('user')

    if (token && userData) {
      try {
        setUser(JSON.parse(userData))
        setIsAuthenticated(true)
      } catch {
        localStorage.removeItem('token')
        localStorage.removeItem('user')
      }
    }
    setLoading(false)
  }, [])

  const login = useCallback(async (username: string, password: string) => {
    setLoading(true)
    try {
      const response = await authApi.login(username, password)
      if (response.data.success && response.data.data) {
        const { token, user: userData } = response.data.data
        localStorage.setItem('token', token)
        localStorage.setItem('user', JSON.stringify(userData))
        setUser(userData)
        setIsAuthenticated(true)
        return { success: true }
      }
      return { success: false, message: response.data.message || '登录失败' }
    } catch (error: any) {
      const message = error.response?.data?.message || '登录失败，请检查用户名和密码'
      return { success: false, message }
    } finally {
      setLoading(false)
    }
  }, [])

  const logout = useCallback(() => {
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    setUser(null)
    setIsAuthenticated(false)
    window.location.href = '/login'
  }, [])

  return {
    isAuthenticated,
    user,
    loading,
    login,
    logout,
  }
}
