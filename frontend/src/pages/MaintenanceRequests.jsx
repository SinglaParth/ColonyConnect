import React, { useEffect, useMemo, useState } from 'react'
import MaintenanceRequestForm from '../components/MaintenanceRequestForm'
import Feedback from '../components/Feedback'
import Loading from '../components/Loading'
import { useAuth } from '../context/AuthContext'
import { cancelMaintenanceRequest, createMaintenanceRequest, deleteMaintenanceRequest, getBuildings, getBuildingsByCommunity, getCommunities, getMaintenanceRequests, getMyMaintenanceRequests, updateMaintenanceRequest, updateMaintenanceStatus } from '../services/api'

const categories = ['PLUMBING', 'ELECTRICAL', 'ELEVATOR', 'CLEANING', 'APPLIANCE', 'COMMON_AREA', 'OTHER']
const priorities = ['LOW', 'MEDIUM', 'HIGH', 'URGENT']
const statuses = ['OPEN', 'ASSIGNED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED']
const transitions = { OPEN: ['ASSIGNED', 'CANCELLED'], ASSIGNED: ['IN_PROGRESS', 'CANCELLED'], IN_PROGRESS: ['COMPLETED'] }
const adminRoles = ['SUPER_ADMIN', 'COMMUNITY_ADMIN', 'BUILDING_ADMIN']

function apiError(error, fallback) {
  if (error.response?.status === 403) return 'You do not have permission to perform this action.'
  if (error.response?.status === 404) return 'Maintenance request not found.'
  return error.response?.data?.error || fallback
}
function label(value) { return value ? value.replaceAll('_', ' ') : '-' }
function date(value) { return value ? new Date(value).toLocaleString() : '-' }

export default function MaintenanceRequests() {
  const { role } = useAuth()
  const isResident = role === 'RESIDENT'
  const canAdmin = adminRoles.includes(role)
  const [requests, setRequests] = useState([])
  const [communities, setCommunities] = useState([])
  const [buildings, setBuildings] = useState([])
  const [communityFilter, setCommunityFilter] = useState('')
  const [buildingFilter, setBuildingFilter] = useState('')
  const [statusFilter, setStatusFilter] = useState('')
  const [priorityFilter, setPriorityFilter] = useState('')
  const [categoryFilter, setCategoryFilter] = useState('')
  const [editing, setEditing] = useState(null)
  const [showForm, setShowForm] = useState(false)
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [feedback, setFeedback] = useState(null)

  async function load() {
    setLoading(true)
    try { setRequests(await (isResident ? getMyMaintenanceRequests() : getMaintenanceRequests())); setFeedback(null) }
    catch (error) { setFeedback({ message: apiError(error, 'Unable to load maintenance requests.') }) }
    finally { setLoading(false) }
  }
  useEffect(() => {
    load()
    if (canAdmin) {
      if (role === 'SUPER_ADMIN' || role === 'COMMUNITY_ADMIN') getCommunities().then(setCommunities).catch(error => setFeedback({ message: apiError(error, 'Unable to load communities.') }))
      else getBuildings().then(data => setCommunities([...new Map(data.map(item => [item.communityId, { id: item.communityId, name: item.communityName || `Community #${item.communityId}` }])).values()])).catch(error => setFeedback({ message: apiError(error, 'Unable to load locations.') }))
    }
  }, [role])

  async function changeCommunity(value) {
    setCommunityFilter(value); setBuildingFilter('')
    if (!value) { setBuildings([]); return }
    try { setBuildings(await getBuildingsByCommunity(value)) } catch (error) { setFeedback({ message: apiError(error, 'Unable to load buildings.') }) }
  }
  async function submit(form) {
    setSaving(true)
    try {
      if (editing) await updateMaintenanceRequest(editing.id, form)
      else await createMaintenanceRequest(form)
      const message = editing ? 'Maintenance request updated.' : 'Maintenance request submitted.'
      setEditing(null); setShowForm(false); await load(); setFeedback({ message, success: true })
    } catch (error) { setFeedback({ message: apiError(error, 'Unable to save maintenance request.') }) }
    finally { setSaving(false) }
  }
  async function statusChange(request, status) {
    try { await updateMaintenanceStatus(request.id, { status }); await load(); setFeedback({ message: 'Maintenance status updated.', success: true }) }
    catch (error) { setFeedback({ message: apiError(error, 'Unable to update maintenance status.') }); await load() }
  }
  async function cancel(request) {
    if (!window.confirm(`Cancel "${request.title}"?`)) return
    try { await cancelMaintenanceRequest(request.id); await load(); setFeedback({ message: 'Maintenance request cancelled.', success: true }) }
    catch (error) { setFeedback({ message: apiError(error, 'Unable to cancel maintenance request.') }) }
  }
  async function remove(request) {
    if (!window.confirm(`Delete "${request.title}"?`)) return
    try { await deleteMaintenanceRequest(request.id); await load(); setFeedback({ message: 'Maintenance request deleted.', success: true }) }
    catch (error) { setFeedback({ message: apiError(error, 'Unable to delete maintenance request.') }) }
  }

  const visible = useMemo(() => requests.filter(request =>
    (!communityFilter || String(request.communityId) === String(communityFilter)) &&
    (!buildingFilter || String(request.buildingId) === String(buildingFilter)) &&
    (!statusFilter || request.status === statusFilter) &&
    (!priorityFilter || request.priority === priorityFilter) &&
    (!categoryFilter || request.category === categoryFilter)
  ), [requests, communityFilter, buildingFilter, statusFilter, priorityFilter, categoryFilter])

  return <div><div className="page-heading"><div><p className="eyebrow">HOME SERVICES</p><h2>{isResident ? 'My maintenance requests' : 'Maintenance requests'}</h2><p className="muted">{isResident ? 'Report and track issues in your home or building.' : 'Review and progress maintenance work.'}</p></div>{isResident && <button className="primary-button compact-button" onClick={() => { setEditing(null); setShowForm(true) }}>+ New request</button>}</div><Feedback {...feedback} />{isResident && (showForm || editing) && <div className="form-card"><h3>{editing ? 'Edit maintenance request' : 'New maintenance request'}</h3><MaintenanceRequestForm initialValue={editing} onSubmit={submit} onCancel={() => { setEditing(null); setShowForm(false) }} loading={saving} /></div>}{canAdmin && <div className="filter-bar maintenance-filters"><label>Community<select value={communityFilter} onChange={event => changeCommunity(event.target.value)}><option value="">All communities</option>{communities.map(item => <option key={item.id} value={item.id}>{item.name}</option>)}</select></label><label>Building<select value={buildingFilter} onChange={event => setBuildingFilter(event.target.value)} disabled={!communityFilter}><option value="">All buildings</option>{buildings.map(item => <option key={item.id} value={item.id}>{item.name}</option>)}</select></label><label>Status<select value={statusFilter} onChange={event => setStatusFilter(event.target.value)}><option value="">All statuses</option>{statuses.map(value => <option key={value} value={value}>{label(value)}</option>)}</select></label><label>Priority<select value={priorityFilter} onChange={event => setPriorityFilter(event.target.value)}><option value="">All priorities</option>{priorities.map(value => <option key={value} value={value}>{value}</option>)}</select></label><label>Category<select value={categoryFilter} onChange={event => setCategoryFilter(event.target.value)}><option value="">All categories</option>{categories.map(value => <option key={value} value={value}>{label(value)}</option>)}</select></label></div>}{loading ? <Loading message="Loading maintenance requests..." /> : visible.length === 0 ? <div className="empty-card"><h2>No maintenance requests found</h2><p className="muted">Submitted requests will appear here.</p></div> : <div className="table-card"><table className="data-table"><thead><tr><th>Request</th><th>Category</th><th>Priority</th><th>Status</th><th>Resident</th><th>Location</th><th>Dates</th><th>Actions</th></tr></thead><tbody>{visible.map(request => <tr key={request.id}><td><strong>{request.title}</strong><small>{request.description}</small></td><td>{label(request.category)}</td><td><span className={`priority-badge priority-${request.priority.toLowerCase()}`}>{request.priority}</span></td><td>{canAdmin && transitions[request.status] ? <select className="status-select" value={request.status} onChange={event => statusChange(request, event.target.value)}>{[request.status, ...transitions[request.status]].map(value => <option key={value} value={value}>{label(value)}</option>)}</select> : <span className={`status-badge status-${request.status.toLowerCase()}`}>{label(request.status)}</span>}</td><td>{request.residentName || `#${request.residentId}`}</td><td>{request.communityName}<small>{request.buildingName}</small></td><td><small>Created: {date(request.createdAt)}</small><small>Updated: {date(request.updatedAt)}</small></td><td className="actions">{isResident && request.status === 'OPEN' && <button onClick={() => { setEditing(request); setShowForm(false) }}>Edit</button>}{(isResident || canAdmin) && ['OPEN', 'ASSIGNED'].includes(request.status) && <button onClick={() => cancel(request)}>Cancel</button>}{role === 'SUPER_ADMIN' && <button className="danger-link" onClick={() => remove(request)}>Delete</button>}</td></tr>)}</tbody></table></div>}</div>
}
