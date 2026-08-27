import React from 'react'
import { Navigate, Route, Routes } from 'react-router-dom'
import ProtectedRoute from './components/ProtectedRoute'
import MainLayout from './layouts/MainLayout'
import Dashboard from './pages/Dashboard'
import Communities from './pages/Communities'
import Buildings from './pages/Buildings'
import Residents from './pages/Residents'
import Complaints from './pages/Complaints'
import Announcements from './pages/Announcements'
import Visitors from './pages/Visitors'
import MaintenanceRequests from './pages/MaintenanceRequests'
import Login from './pages/Login'
import NotFound from './pages/NotFound'
import Placeholder from './pages/Placeholder'

const allRoles = ['SUPER_ADMIN', 'COMMUNITY_ADMIN', 'BUILDING_ADMIN', 'RESIDENT', 'SECURITY_GUARD']

export default function App() {
  return <Routes><Route path="/login" element={<Login />} /><Route element={<ProtectedRoute roles={allRoles} />}><Route element={<MainLayout />}><Route path="/dashboard" element={<Dashboard />} /><Route path="/communities" element={<Communities />} /><Route path="/buildings" element={<Buildings />} /><Route path="/residents" element={<ProtectedRoute roles={['SUPER_ADMIN', 'COMMUNITY_ADMIN', 'BUILDING_ADMIN']} />}><Route index element={<Residents />} /></Route><Route path="/complaints" element={<ProtectedRoute roles={['SUPER_ADMIN', 'COMMUNITY_ADMIN', 'BUILDING_ADMIN', 'RESIDENT']} />}><Route index element={<Complaints />} /></Route><Route path="/announcements" element={<Announcements />} /><Route path="/visitors" element={<Visitors />} /><Route path="/maintenance-requests" element={<ProtectedRoute roles={['SUPER_ADMIN', 'COMMUNITY_ADMIN', 'BUILDING_ADMIN', 'RESIDENT']} />}><Route index element={<MaintenanceRequests />} /></Route></Route></Route><Route path="/" element={<Navigate to="/dashboard" replace />} /><Route path="*" element={<NotFound />} /></Routes>
}
