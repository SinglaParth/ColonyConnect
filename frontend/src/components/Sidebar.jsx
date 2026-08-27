import React from 'react'
import { NavLink } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

const links = {
  SUPER_ADMIN: [['/dashboard', 'Dashboard'], ['/communities', 'Communities'], ['/buildings', 'Buildings'], ['/residents', 'Residents'], ['/complaints', 'Complaints'], ['/announcements', 'Announcements'], ['/visitors', 'Visitors'], ['/maintenance-requests', 'Maintenance']],
  COMMUNITY_ADMIN: [['/dashboard', 'Dashboard'], ['/buildings', 'Buildings'], ['/residents', 'Residents'], ['/complaints', 'Complaints'], ['/announcements', 'Announcements'], ['/visitors', 'Visitors'], ['/maintenance-requests', 'Maintenance']],
  BUILDING_ADMIN: [['/dashboard', 'Dashboard'], ['/residents', 'Residents'], ['/complaints', 'Complaints'], ['/announcements', 'Announcements'], ['/visitors', 'Visitors'], ['/maintenance-requests', 'Maintenance']],
  RESIDENT: [['/dashboard', 'Dashboard'], ['/complaints', 'My Complaints'], ['/maintenance-requests', 'My Maintenance'], ['/visitors', 'My Visitors'], ['/announcements', 'Announcements']],
  SECURITY_GUARD: [['/dashboard', 'Dashboard'], ['/visitors', 'Visitors'], ['/announcements', 'Announcements']]
}

export default function Sidebar() {
  const { role } = useAuth()
  return (
    <aside className="sidebar">
      <div className="brand-mark">CC</div>
      <div className="brand-name">Colony<span>Connect</span></div>
      <nav>{(links[role] ?? []).map(([to, label]) => <NavLink key={to} to={to} className={({ isActive }) => isActive ? 'nav-link active' : 'nav-link'}>{label}</NavLink>)}</nav>
    </aside>
  )
}
