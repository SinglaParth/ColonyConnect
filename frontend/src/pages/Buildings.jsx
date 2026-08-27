import React, { useEffect, useMemo, useState } from 'react'
import BuildingForm from '../components/BuildingForm'
import Feedback from '../components/Feedback'
import Loading from '../components/Loading'
import { createBuilding, deleteBuilding, getBuildings, getCommunities, getBuildingsByCommunity, updateBuilding } from '../services/api'
import { useAuth } from '../context/AuthContext'

function apiError(error, fallback) {
  if (error.response?.status === 403) return 'You do not have permission to perform this action.'
  return error.response?.data?.error || fallback
}

export default function Buildings() {
  const { role } = useAuth()
  const canManage = role === 'SUPER_ADMIN' || role === 'COMMUNITY_ADMIN'
  const [buildings, setBuildings] = useState([])
  const [communities, setCommunities] = useState([])
  const [selectedCommunity, setSelectedCommunity] = useState('')
  const [editing, setEditing] = useState(null)
  const [showForm, setShowForm] = useState(false)
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [feedback, setFeedback] = useState(null)

  async function loadBuildings(communityId = selectedCommunity) {
    setLoading(true)
    try { setBuildings(communityId ? await getBuildingsByCommunity(communityId) : await getBuildings()); setFeedback(null) } catch (error) { setFeedback({ message: apiError(error, 'Unable to load buildings.') }) } finally { setLoading(false) }
  }
  useEffect(() => {
    loadBuildings()
    if (canManage) getCommunities().then(setCommunities).catch(error => setFeedback({ message: apiError(error, 'Unable to load communities.') }))
  }, [])
  const visibleBuildings = useMemo(() => selectedCommunity ? buildings.filter(building => String(building.communityId) === String(selectedCommunity)) : buildings, [buildings, selectedCommunity])
  async function submit(form) {
    setSaving(true)
    try { const message = editing ? 'Building updated successfully.' : 'Building created successfully.'; if (editing) await updateBuilding(editing.id, form); else await createBuilding(form); setEditing(null); setShowForm(false); await loadBuildings(); setFeedback({ message, success: true }) } catch (error) { setFeedback({ message: apiError(error, 'Unable to save building.') }) } finally { setSaving(false) }
  }
  async function remove(building) {
    if (!window.confirm(`Delete ${building.name}?`)) return
    try { await deleteBuilding(building.id); await loadBuildings(); setFeedback({ message: 'Building deleted successfully.', success: true }) } catch (error) { setFeedback({ message: apiError(error, 'Unable to delete building.') }) }
  }

  return <div><div className="page-heading"><div><p className="eyebrow">STRUCTURE</p><h2>Buildings</h2><p className="muted">Explore buildings and their community relationships.</p></div>{canManage && <button className="primary-button compact-button" onClick={() => { setEditing(null); setShowForm(true) }}>+ Add building</button>}</div><Feedback {...feedback} /><div className="filter-bar"><label>Filter by community<select value={selectedCommunity} onChange={event => { setSelectedCommunity(event.target.value); loadBuildings(event.target.value) }}><option value="">All communities</option>{communities.map(community => <option key={community.id} value={community.id}>{community.name}</option>)}</select></label></div>{(showForm || editing) && <div className="form-card"><h3>{editing ? 'Edit building' : 'New building'}</h3><BuildingForm communities={communities} initialValue={editing} onSubmit={submit} onCancel={() => { setEditing(null); setShowForm(false) }} loading={saving} /></div>}{loading ? <Loading message="Loading buildings..." /> : visibleBuildings.length === 0 ? <div className="empty-card"><h2>No buildings found</h2><p className="muted">Try another community or create a building.</p></div> : <div className="table-card"><table className="data-table"><thead><tr><th>Building</th><th>Community</th><th>Created</th>{canManage && <th>Actions</th>}</tr></thead><tbody>{visibleBuildings.map(building => <tr key={building.id}><td><strong>{building.name}</strong><small>#{building.id}</small></td><td><span className="community-tag">{building.communityName || `Community #${building.communityId}`}</span></td><td>{building.createdAt ? new Date(building.createdAt).toLocaleDateString() : '-'}</td>{canManage && <td className="actions"><button onClick={() => { setEditing(building); setShowForm(false) }}>Edit</button><button className="danger-link" onClick={() => remove(building)}>Delete</button></td>}</tr>)}</tbody></table></div>}</div>
}
