import React, { useEffect, useState } from 'react'
import ResidentForm from '../components/ResidentForm'
import Feedback from '../components/Feedback'
import Loading from '../components/Loading'
import { useAuth } from '../context/AuthContext'
import { createResident, deleteResident, getBuildingsByCommunity, getCommunities, getResidents, getResidentsByBuilding, getResidentsByCommunity, updateResident } from '../services/api'

function apiError(error, fallback) {
  if (error.response?.status === 403) return 'You do not have permission to perform this action.'
  return error.response?.data?.error || fallback
}

export default function Residents() {
  const { role } = useAuth()
  const canCreateOrEdit = ['SUPER_ADMIN', 'COMMUNITY_ADMIN', 'BUILDING_ADMIN'].includes(role)
  const canDelete = ['SUPER_ADMIN', 'COMMUNITY_ADMIN'].includes(role)
  const [residents, setResidents] = useState([])
  const [communities, setCommunities] = useState([])
  const [buildings, setBuildings] = useState([])
  const [communityFilter, setCommunityFilter] = useState('')
  const [buildingFilter, setBuildingFilter] = useState('')
  const [editing, setEditing] = useState(null)
  const [showForm, setShowForm] = useState(false)
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [feedback, setFeedback] = useState(null)

  async function loadResidents(communityId = communityFilter, buildingId = buildingFilter) {
    setLoading(true)
    try {
      const data = buildingId ? await getResidentsByBuilding(buildingId) : communityId ? await getResidentsByCommunity(communityId) : await getResidents()
      setResidents(data)
    } catch (error) { setFeedback({ message: apiError(error, 'Unable to load residents.') }) } finally { setLoading(false) }
  }

  useEffect(() => {
    loadResidents()
    getCommunities().then(setCommunities).catch(error => setFeedback({ message: apiError(error, 'Unable to load communities.') }))
  }, [])

  async function changeCommunity(value, preserveBuilding = false) {
    if (!preserveBuilding) setBuildingFilter('')
    setCommunityFilter(value)
    if (!value) { setBuildings([]); await loadResidents('', '') ; return }
    try { setBuildings(await getBuildingsByCommunity(value)); await loadResidents(value, preserveBuilding ? buildingFilter : '') } catch (error) { setFeedback({ message: apiError(error, 'Unable to load buildings.') }) }
  }

  async function changeBuilding(value) {
    setBuildingFilter(value)
    await loadResidents(communityFilter, value)
  }

  async function submit(form) {
    setSaving(true)
    try {
      if (editing) await updateResident(editing.id, form)
      else await createResident(form)
      const message = editing ? 'Resident updated successfully.' : 'Resident created successfully.'
      setEditing(null); setShowForm(false)
      await loadResidents()
      setFeedback({ message, success: true })
    } catch (error) { setFeedback({ message: apiError(error, 'Unable to save resident.') }) } finally { setSaving(false) }
  }

  async function remove(resident) {
    if (!window.confirm(`Delete ${resident.name}?`)) return
    try { await deleteResident(resident.id); await loadResidents(); setFeedback({ message: 'Resident deleted successfully.', success: true }) } catch (error) { setFeedback({ message: apiError(error, 'Unable to delete resident.') }) }
  }

  function openEdit(resident) {
    setEditing(resident); setShowForm(false)
    changeCommunity(String(resident.communityId), true)
  }

  return <div><div className="page-heading"><div><p className="eyebrow">DIRECTORY</p><h2>Residents</h2><p className="muted">Manage resident accounts and their community assignments.</p></div>{canCreateOrEdit && <button className="primary-button compact-button" onClick={() => { setEditing(null); setShowForm(true) }}>+ Add resident</button>}</div><Feedback {...feedback} /><div className="filter-bar resident-filters"><label>Community<select value={communityFilter} onChange={event => changeCommunity(event.target.value)}><option value="">All communities</option>{communities.map(community => <option key={community.id} value={community.id}>{community.name}</option>)}</select></label><label>Building<select value={buildingFilter} onChange={event => changeBuilding(event.target.value)} disabled={!communityFilter}><option value="">All buildings</option>{buildings.map(building => <option key={building.id} value={building.id}>{building.name}</option>)}</select></label></div>{(showForm || editing) && <div className="form-card"><h3>{editing ? 'Edit resident' : 'New resident'}</h3><ResidentForm communities={communities} buildings={buildings} initialValue={editing} onCommunityChange={value => changeCommunity(value)} onSubmit={submit} onCancel={() => { setEditing(null); setShowForm(false) }} loading={saving} /></div>}{loading ? <Loading message="Loading residents..." /> : residents.length === 0 ? <div className="empty-card"><h2>No residents found</h2><p className="muted">Try another filter or create a resident.</p></div> : <div className="table-card"><table className="data-table"><thead><tr><th>Resident</th><th>Email</th><th>Community</th><th>Building</th><th>Role</th>{canCreateOrEdit && <th>Actions</th>}</tr></thead><tbody>{residents.map(resident => <tr key={resident.id}><td><strong>{resident.name}</strong><small>#{resident.id}</small></td><td>{resident.email}</td><td>#{resident.communityId}</td><td>#{resident.buildingId}</td><td><span className="community-tag">{resident.role}</span></td>{canCreateOrEdit && <td className="actions"><button onClick={() => openEdit(resident)}>Edit</button>{canDelete && <button className="danger-link" onClick={() => remove(resident)}>Delete</button>}</td>}</tr>)}</tbody></table></div>}</div>
}
