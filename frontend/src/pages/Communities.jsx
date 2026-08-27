import React, { useEffect, useState } from 'react'
import CommunityForm from '../components/CommunityForm'
import Feedback from '../components/Feedback'
import Loading from '../components/Loading'
import { createCommunity, deleteCommunity, getCommunities, updateCommunity } from '../services/api'
import { useAuth } from '../context/AuthContext'

function apiError(error, fallback) {
  if (error.response?.status === 403) return 'You do not have permission to perform this action.'
  return error.response?.data?.error || fallback
}

export default function Communities() {
  const { role } = useAuth()
  const canManage = role === 'SUPER_ADMIN'
  const [communities, setCommunities] = useState([])
  const [editing, setEditing] = useState(null)
  const [showForm, setShowForm] = useState(false)
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [feedback, setFeedback] = useState(null)

  async function load() {
    setLoading(true)
    try { setCommunities(await getCommunities()); setFeedback(null) } catch (error) { setFeedback({ message: apiError(error, 'Unable to load communities.') }) } finally { setLoading(false) }
  }
  useEffect(() => { load() }, [])
  async function submit(form) {
    setSaving(true)
    try { const message = editing ? 'Community updated successfully.' : 'Community created successfully.'; if (editing) await updateCommunity(editing.id, form); else await createCommunity(form); setEditing(null); setShowForm(false); await load(); setFeedback({ message, success: true }) } catch (error) { setFeedback({ message: apiError(error, 'Unable to save community.') }) } finally { setSaving(false) }
  }
  async function remove(community) {
    if (!window.confirm(`Delete ${community.name}? This may fail if it still contains related records.`)) return
    try { await deleteCommunity(community.id); await load(); setFeedback({ message: 'Community deleted successfully.', success: true }) } catch (error) { setFeedback({ message: apiError(error, 'Unable to delete community.') }) }
  }

  return <div><div className="page-heading"><div><p className="eyebrow">DIRECTORY</p><h2>Communities</h2><p className="muted">Manage the communities connected to ColonyConnect.</p></div>{canManage && <button className="primary-button compact-button" onClick={() => { setEditing(null); setShowForm(true) }}>+ Add community</button>}</div><Feedback {...feedback} />{(showForm || editing) && <div className="form-card"><h3>{editing ? 'Edit community' : 'New community'}</h3><CommunityForm initialValue={editing} onSubmit={submit} onCancel={() => { setEditing(null); setShowForm(false) }} loading={saving} /></div>}{loading ? <Loading message="Loading communities..." /> : communities.length === 0 ? <div className="empty-card"><h2>No communities yet</h2><p className="muted">Create your first community to get started.</p></div> : <div className="table-card"><table className="data-table"><thead><tr><th>Name</th><th>Location</th><th>Pincode</th><th>Created</th>{canManage && <th>Actions</th>}</tr></thead><tbody>{communities.map(community => <tr key={community.id}><td><strong>{community.name}</strong><small>#{community.id}</small></td><td>{community.address}, {community.city}, {community.state}</td><td>{community.pincode}</td><td>{community.createdAt ? new Date(community.createdAt).toLocaleDateString() : '-'}</td>{canManage && <td className="actions"><button onClick={() => { setEditing(community); setShowForm(false) }}>Edit</button><button className="danger-link" onClick={() => remove(community)}>Delete</button></td>}</tr>)}</tbody></table></div>}</div>
}
