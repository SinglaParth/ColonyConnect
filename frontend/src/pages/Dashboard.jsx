import React, { useEffect, useState } from 'react'
import api from '../api/api'
import Loading from '../components/Loading'
import { useAuth } from '../context/AuthContext'

const labels = { totalUsers: 'Total users', totalCommunities: 'Communities', totalBuildings: 'Buildings', totalResidents: 'Residents', totalComplaints: 'Total complaints', openComplaints: 'Open complaints', inProgressComplaints: 'In progress', resolvedComplaints: 'Resolved complaints', closedComplaints: 'Closed complaints', totalVisitors: 'Total visitors', expectedVisitors: 'Expected visitors', checkedInVisitors: 'Checked in', checkedOutVisitors: 'Checked out', checkedOutToday: 'Checked out today', totalMaintenanceRequests: 'Maintenance requests', openMaintenanceRequests: 'Open maintenance', assignedMaintenanceRequests: 'Assigned maintenance', inProgressMaintenanceRequests: 'Maintenance in progress', completedMaintenanceRequests: 'Completed maintenance', cancelledMaintenanceRequests: 'Cancelled maintenance', totalAnnouncements: 'Announcements', totalRelevantAnnouncements: 'Relevant announcements', relevantAnnouncementCount: 'Relevant announcements', currentlyCheckedInVisitors: 'Currently checked in' }

export default function Dashboard() {
  const { role } = useAuth()
  const [dashboard, setDashboard] = useState(null)
  const [error, setError] = useState('')
  useEffect(() => { api.get('/dashboard').then(({ data }) => setDashboard(data)).catch(err => setError(err.response?.data?.error || 'Dashboard data is unavailable.')) }, [])
  if (error) return <div className="state-card error-text">{error}</div>
  if (!dashboard) return <Loading message="Loading your dashboard..." />
  const stats = Object.entries(dashboard.statistics || {})
  return <div><div className="page-heading"><div><p className="eyebrow">OVERVIEW</p><h2>{role?.replaceAll('_', ' ')} dashboard</h2><p className="muted">Live information from your ColonyConnect workspace.</p></div><span className="role-pill">{dashboard.role?.replaceAll('_', ' ')}</span></div>{(dashboard.communityId || dashboard.buildingId) && <div className="scope-line">{dashboard.communityId && `Community #${dashboard.communityId}`}{dashboard.buildingId && `  ·  Building #${dashboard.buildingId}`}</div>}<div className="stats-grid">{stats.map(([key, value]) => <article className="stat-card" key={key}><span>{labels[key] || key.replaceAll(/([A-Z])/g, ' $1')}</span><strong>{value}</strong></article>)}</div></div>
}
