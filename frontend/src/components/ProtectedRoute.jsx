import React from 'react'
import { Navigate, Outlet } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

export default function ProtectedRoute({ roles }) {
  const { auth } = useAuth()
  if (!auth?.token) return <Navigate to="/login" replace />
  if (roles && !roles.includes(auth.role)) return <Navigate to="/dashboard" replace />
  return <Outlet />
}
