import React, { useEffect, useMemo, useState } from 'react'
import VisitorForm from '../components/VisitorForm'
import Feedback from '../components/Feedback'
import Loading from '../components/Loading'
import { useAuth } from '../context/AuthContext'
import { checkInVisitor, checkOutVisitor, createVisitor, deleteVisitor, getBuildings, getBuildingsByCommunity, getCommunities, getMyVisitors, getResidents, getVisitors, rejectVisitor } from '../services/api'

const statuses = ['EXPECTED', 'CHECKED_IN', 'CHECKED_OUT', 'REJECTED']
const adminRoles = ['SUPER_ADMIN', 'COMMUNITY_ADMIN', 'BUILDING_ADMIN', 'SECURITY_GUARD']
function apiError(error, fallback) {
  if (error.response?.status === 403) return 'You do not have permission to perform this action.'
  if (error.response?.status === 404) return 'Visitor not found.'
  return error.response?.data?.error || fallback
}
function label(value) { return value ? value.replaceAll('_', ' ') : '-' }
function date(value) { return value ? new Date(value).toLocaleString() : '-' }

export default function Visitors() {
  const { role } = useAuth()
  const isResident = role === 'RESIDENT'
  const canManage = adminRoles.includes(role)
  const canDelete = role === 'SUPER_ADMIN' || role === 'COMMUNITY_ADMIN'
  const [visitors, setVisitors] = useState([])
  const [communities, setCommunities] = useState([])
  const [buildings, setBuildings] = useState([])
  const [residents, setResidents] = useState([])
  const [communityFilter, setCommunityFilter] = useState('')
  const [buildingFilter, setBuildingFilter] = useState('')
  const [statusFilter, setStatusFilter] = useState('')
  const [showForm, setShowForm] = useState(false)
  const [saving, setSaving] = useState(false)
  const [loading, setLoading] = useState(true)
  const [feedback, setFeedback] = useState(null)

  async function load() {
    setLoading(true)
    try { setVisitors(await (isResident ? getMyVisitors() : getVisitors())); setFeedback(null) }
    catch (error) { setFeedback({ message: apiError(error, 'Unable to load visitors.') }) }
    finally { setLoading(false) }
  }
  useEffect(() => {
    load()
    if (canManage) {
      if (role === 'SUPER_ADMIN' || role === 'COMMUNITY_ADMIN') getCommunities().then(setCommunities).catch(error => setFeedback({ message: apiError(error, 'Unable to load communities.') }))
      else getBuildings().then(data => setCommunities([...new Map(data.map(item => [item.communityId, { id: item.communityId, name: item.communityName || `Community #${item.communityId}` }])).values()])).catch(error => setFeedback({ message: apiError(error, 'Unable to load locations.') }))
      if (role !== 'SECURITY_GUARD') getResidents().then(setResidents).catch(error => setFeedback({ message: apiError(error, 'Unable to load resident hosts.') }))
    }
  }, [role])
  async function changeCommunity(value) {
    setCommunityFilter(value); setBuildingFilter('')
    if (!value) { setBuildings([]); return }
    try { setBuildings(await getBuildingsByCommunity(value)) } catch (error) { setFeedback({ message: apiError(error, 'Unable to load buildings.') }) }
  }
  async function submit(form) {
    setSaving(true)
    try { await createVisitor(form); setShowForm(false); await load(); setFeedback({ message: 'Visitor registered successfully.', success: true }) }
    catch (error) { setFeedback({ message: apiError(error, 'Unable to register visitor.') }) }
    finally { setSaving(false) }
  }
  async function transition(visitor, action, success) {
    try { await action(visitor.id); await load(); setFeedback({ message: success, success: true }) }
    catch (error) { setFeedback({ message: apiError(error, 'Unable to update visitor status.') }) }
  }
  async function remove(visitor) {
    if (!window.confirm(`Delete visitor "${visitor.name}"?`)) return
    try { await deleteVisitor(visitor.id); await load(); setFeedback({ message: 'Visitor deleted successfully.', success: true }) }
    catch (error) { setFeedback({ message: apiError(error, 'Unable to delete visitor.') }) }
  }
  const visible = useMemo(() => visitors.filter(visitor =>
    (!communityFilter || String(visitor.communityId) === String(communityFilter)) &&
    (!buildingFilter || String(visitor.buildingId) === String(buildingFilter)) &&
    (!statusFilter || visitor.status === statusFilter)
  ), [visitors, communityFilter, buildingFilter, statusFilter])

  return <div><div className="page-heading"><div><p className="eyebrow">FRONT DESK</p><h2>{isResident ? 'My visitors' : 'Visitors'}</h2><p className="muted">{isResident ? 'Track visitors registered for you.' : 'Register and manage community visitors.'}</p></div>{canManage && <button className="primary-button compact-button" onClick={() => setShowForm(true)}>+ Add visitor</button>}</div><Feedback {...feedback} />{canManage && showForm && <div className="form-card"><h3>Register visitor</h3><VisitorForm communities={communities} buildings={buildings} residents={residents} onCommunityChange={changeCommunity} onSubmit={submit} onCancel={() => setShowForm(false)} loading={saving} /></div>}{canManage && <div className="filter-bar visitor-filters"><label>Community<select value={communityFilter} onChange={event => changeCommunity(event.target.value)}><option value="">All communities</option>{communities.map(item => <option key={item.id} value={item.id}>{item.name}</option>)}</select></label><label>Building<select value={buildingFilter} onChange={event => setBuildingFilter(event.target.value)} disabled={!communityFilter}><option value="">All buildings</option>{buildings.map(item => <option key={item.id} value={item.id}>{item.name}</option>)}</select></label><label>Status<select value={statusFilter} onChange={event => setStatusFilter(event.target.value)}><option value="">All statuses</option>{statuses.map(item => <option key={item} value={item}>{label(item)}</option>)}</select></label></div>}{loading ? <Loading message="Loading visitors..." /> : visible.length === 0 ? <div className="empty-card"><h2>No visitors found</h2><p className="muted">Registered visitors will appear here.</p></div> : <div className="table-card"><table className="data-table"><thead><tr><th>Visitor</th><th>Purpose</th><th>Host</th><th>Location</th><th>Status</th><th>Times</th>{canManage && <th>Actions</th>}</tr></thead><tbody>{visible.map(visitor => <tr key={visitor.id}><td><strong>{visitor.name}</strong><small>{visitor.phoneNumber}</small></td><td>{visitor.purpose}</td><td>{visitor.residentHostName || 'Not specified'}</td><td>{visitor.communityName}<small>{visitor.buildingName}</small></td><td><span className={`status-badge status-${visitor.status.toLowerCase()}`}>{label(visitor.status)}</span></td><td><small>In: {date(visitor.checkInTime)}</small><small>Out: {date(visitor.checkOutTime)}</small></td>{canManage && <td className="actions">{visitor.status === 'EXPECTED' && <><button onClick={() => transition(visitor, checkInVisitor, 'Visitor checked in.')}>Check in</button><button onClick={() => window.confirm('Reject this visitor?') && transition(visitor, rejectVisitor, 'Visitor rejected.')}>Reject</button></>}{visitor.status === 'CHECKED_IN' && <button onClick={() => transition(visitor, checkOutVisitor, 'Visitor checked out.')}>Check out</button>}{canDelete && <button className="danger-link" onClick={() => remove(visitor)}>Delete</button>}</td>}</tr>)}</tbody></table></div>}</div>
}
