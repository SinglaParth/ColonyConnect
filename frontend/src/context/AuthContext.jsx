import React, { createContext, useContext, useMemo, useState } from 'react'
import api from '../api/api'
import { clearAuth, getStoredAuth, storeAuth } from '../utils/auth'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [auth, setAuth] = useState(getStoredAuth)

  async function login(email, password) {
    const { data } = await api.post('/auth/login', { email, password })
    storeAuth(data)
    setAuth(data)
    return data
  }

  function logout() {
    clearAuth()
    setAuth(null)
  }

  const value = useMemo(() => ({
    auth,
    user: auth,
    token: auth?.token ?? null,
    role: auth?.role ?? null,
    login,
    logout
  }), [auth])

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  return useContext(AuthContext)
}
