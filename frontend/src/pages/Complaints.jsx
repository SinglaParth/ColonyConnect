import React, { useEffect, useMemo, useState } from 'react'
import ComplaintForm from '../components/ComplaintForm'
import Feedback from '../components/Feedback'
import Loading from '../components/Loading'
import { useAuth } from '../context/AuthContext'
import { createComplaint, deleteComplaint, getBuildingsByCommunity, getCommunities, getComplaints, getMyComplaints, updateComplaintStatus } from '../services/api'

const statuses = ['OPEN', 'IN_PROGRESS', 'RESOLVED', 'CLOSED']
const adminRoles = ['SUPER_ADMIN', 'COMMUNITY_ADMIN', 'BUILDING_ADMIN']

function apiError(error, fallback) {
  if (error.response?.status === 403) return 'You do not have permission to perform this action.'
  if (error.response?.status === 404) return 'Complaint not found.'
  return error.response?.data?.error || fallback
}

function display(value) { return value ? value.replaceAll('_', ' ') : '-' }

export default function Complaints() {
  const { role } = useAuth()
  const isResident = role === 'RESIDENT'
  const canManageStatus = adminRoles.includes(role)
  const canDelete = role === 'SUPER_ADMIN'
  const [complaints, setComplaints] = useState([])
  const [communities, setCommunities] = useState([])
  const [buildings, setBuildings] = useState([])
  const [communityFilter, setCommunityFilter] = useState('')
  const [buildingFilter, setBuildingFilter] = useState('')
  const [statusFilter, setStatusFilter] = useState('')
  const [categoryFilter, setCategoryFilter] = useState('')
  const [showForm, setShowForm] = useState(false)
  const [saving, setSaving] = useState(false)
  const [loading, setLoading] = useState(true)
  const [feedback, setFeedback] = useState(null)

  async function load() {
    setLoading(true)
    try { setComplaints(await (isResident ? getMyComplaints() : getComplaints())); setFeedback(null) }
    catch (error) { setFeedback({ message: apiError(error, 'Unable to load complaints.') }) }
    finally { setLoading(false) }
  }

  useEffect(() => {
    load()
    if (role === 'SUPER_ADMIN' || role === 'COMMUNITY_ADMIN') getCommunities().then(setCommunities).catch(error => setFeedback({ message: apiError(error, 'Unable to load communities.') }))
  }, [isResident])

  async function changeCommunity(value) {
    setCommunityFilter(value); setBuildingFilter('')
    if (!value) { setBuildings([]); return }
    try { setBuildings(await getBuildingsByCommunity(value)) } catch (error) { setFeedback({ message: apiError(error, 'Unable to load buildings.') }) }
  }

  async function submit(form) {
    setSaving(true)
    try { await createComplaint(form); setShowForm(false); await load(); setFeedback({ message: 'Complaint created successfully.', success: true }) }
    catch (error) { setFeedback({ message: apiError(error, 'Unable to create complaint.') }) }
    finally { setSaving(false) }
  }

  async function changeStatus(complaint, status) {
    try { await updateComplaintStatus(complaint.id, { status }); await load(); setFeedback({ message: 'Complaint status updated.', success: true }) }
    catch (error) { setFeedback({ message: apiError(error, 'Unable to update complaint status.') }) }
  }

  async function remove(complaint) {
    if (!window.confirm(`Delete complaint "${complaint.title}"?`)) return
    try { await deleteComplaint(complaint.id); await load(); setFeedback({ message: 'Complaint deleted successfully.', success: true }) }
    catch (error) { setFeedback({ message: apiError(error, 'Unable to delete complaint.') }) }
  }

  const visible = useMemo(() => complaints.filter(complaint =>
    (!communityFilter || String(complaint.communityId) === String(communityFilter)) &&
    (!buildingFilter || String(complaint.buildingId) === String(buildingFilter)) &&
    (!statusFilter || complaint.status === statusFilter) &&
    (!categoryFilter || complaint.category === categoryFilter)
  ), [complaints, communityFilter, buildingFilter, statusFilter, categoryFilter])

  return <div><div className="page-heading"><div><p className="eyebrow">COMMUNITY CARE</p><h2>{isResident ? 'My complaints' : 'Complaints'}</h2><p className="muted">{isResident ? 'Track issues you have reported.' : 'Review and manage reported community issues.'}</p></div>{isResident && <button className="primary-button compact-button" onClick={() => setShowForm(true)}>+ New complaint</button>}</div><Feedback {...feedback} />{showForm && <div className="form-card"><h3>New complaint</h3><ComplaintForm onSubmit={submit} onCancel={() => setShowForm(false)} loading={saving} /></div>}{!isResident && <div className="filter-bar complaint-filters"><label>Community<select value={communityFilter} onChange={event => changeCommunity(event.target.value)}><option value="">All communities</option>{communities.map(community => <option key={community.id} value={community.id}>{community.name}</option>)}</select></label><label>Building<select value={buildingFilter} onChange={event => setBuildingFilter(event.target.value)} disabled={!communityFilter}><option value="">All buildings</option>{buildings.map(building => <option key={building.id} value={building.id}>{building.name}</option>)}</select></label><label>Status<select value={statusFilter} onChange={event => setStatusFilter(event.target.value)}><option value="">All statuses</option>{statuses.map(status => <option key={status} value={status}>{display(status)}</option>)}</select></label><label>Category<select value={categoryFilter} onChange={event => setCategoryFilter(event.target.value)}><option value="">All categories</option>{['PLUMBING', 'ELECTRICITY', 'CLEANLINESS', 'SECURITY', 'NOISE', 'OTHER'].map(category => <option key={category} value={category}>{display(category)}</option>)}</select></label></div>}{loading ? <Loading message="Loading complaints..." /> : visible.length === 0 ? <div className="empty-card"><h2>No complaints found</h2><p className="muted">{isResident ? 'Create a complaint when you need help.' : 'Try another filter.'}</p></div> : <div className="table-card"><table className="data-table"><thead><tr><th>Complaint</th><th>Category</th><th>Status</th><th>Resident</th><th>Location</th><th>Created</th>{(canManageStatus || canDelete) && <th>Actions</th>}</tr></thead><tbody>{visible.map(complaint => <tr key={complaint.id}><td><strong>{complaint.title}</strong><small>{complaint.description}</small></td><td><span className="community-tag">{display(complaint.category)}</span></td><td>{canManageStatus ? <select className="status-select" value={complaint.status} onChange={event => changeStatus(complaint, event.target.value)}>{statuses.map(status => <option key={status} value={status}>{display(status)}</option>)}</select> : <span className={`status-badge status-${complaint.status.toLowerCase()}`}>{display(complaint.status)}</span>}</td><td>{complaint.residentName || `#${complaint.residentId}`}</td><td>Community #{complaint.communityId}<small>Building #{complaint.buildingId}</small></td><td>{complaint.createdAt ? new Date(complaint.createdAt).toLocaleDateString() : '-'}</td>{(canManageStatus || canDelete) && <td className="actions">{canDelete && <button className="danger-link" onClick={() => remove(complaint)}>Delete</button>}</td>}</tr>)}</tbody></table></div>}</div>
}
