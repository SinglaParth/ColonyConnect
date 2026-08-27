import React, { useEffect, useMemo, useState } from 'react'
import AnnouncementForm from '../components/AnnouncementForm'
import Feedback from '../components/Feedback'
import Loading from '../components/Loading'
import { useAuth } from '../context/AuthContext'
import { createAnnouncement, deleteAnnouncement, getAnnouncements, getAnnouncementsByBuilding, getBuildings, getBuildingsByCommunity, getCommunities, getMyAnnouncements, updateAnnouncement } from '../services/api'

const adminRoles = ['SUPER_ADMIN', 'COMMUNITY_ADMIN', 'BUILDING_ADMIN']

function apiError(error, fallback) {
  if (error.response?.status === 403) return 'You do not have permission to perform this action.'
  if (error.response?.status === 404) return 'Announcement not found.'
  return error.response?.data?.error || fallback
}

function date(value) { return value ? new Date(value).toLocaleString() : '-' }

export default function Announcements() {
  const { role } = useAuth()
  const isScopedUser = role === 'RESIDENT' || role === 'SECURITY_GUARD'
  const canManage = adminRoles.includes(role)
  const canDelete = role === 'SUPER_ADMIN' || role === 'COMMUNITY_ADMIN'
  const [announcements, setAnnouncements] = useState([])
  const [communities, setCommunities] = useState([])
  const [buildings, setBuildings] = useState([])
  const [communityFilter, setCommunityFilter] = useState('')
  const [buildingFilter, setBuildingFilter] = useState('')
  const [editing, setEditing] = useState(null)
  const [showForm, setShowForm] = useState(false)
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [feedback, setFeedback] = useState(null)

  async function load() {
    setLoading(true)
    try { setAnnouncements(await (isScopedUser ? getMyAnnouncements() : getAnnouncements())); setFeedback(null) }
    catch (error) { setFeedback({ message: apiError(error, 'Unable to load announcements.') }) }
    finally { setLoading(false) }
  }

  useEffect(() => {
    load()
    if (role === 'SUPER_ADMIN' || role === 'COMMUNITY_ADMIN') {
      getCommunities().then(setCommunities).catch(error => setFeedback({ message: apiError(error, 'Unable to load communities.') }))
    } else if (role === 'BUILDING_ADMIN') {
      getBuildings().then(data => {
        setCommunities([...new Map(data.map(building => [building.communityId, { id: building.communityId, name: building.communityName || `Community #${building.communityId}` }])).values()])
      }).catch(error => setFeedback({ message: apiError(error, 'Unable to load announcement locations.') }))
    }
  }, [role])

  async function changeCommunity(value, preserveBuilding = false) {
    setCommunityFilter(value)
    if (!preserveBuilding) setBuildingFilter('')
    if (!value) { setBuildings([]); return }
    try { setBuildings(await getBuildingsByCommunity(value)) } catch (error) { setFeedback({ message: apiError(error, 'Unable to load buildings.') }) }
  }

  async function changeBuilding(value) {
    setBuildingFilter(value)
    if (!value) { await load(); return }
    try { setAnnouncements(await getAnnouncementsByBuilding(value)) } catch (error) { setFeedback({ message: apiError(error, 'Unable to load announcements.') }) }
  }

  async function submit(form) {
    setSaving(true)
    try {
      if (editing) await updateAnnouncement(editing.id, form)
      else await createAnnouncement(form)
      setEditing(null); setShowForm(false)
      setFeedback(null)
      await load()
      setFeedback({ message: editing ? 'Announcement updated successfully.' : 'Announcement published successfully.', success: true })
    } catch (error) { setFeedback({ message: apiError(error, 'Unable to save announcement.') }) }
    finally { setSaving(false) }
  }

  async function remove(announcement) {
    if (!window.confirm(`Delete "${announcement.title}"?`)) return
    try { await deleteAnnouncement(announcement.id); await load(); setFeedback({ message: 'Announcement deleted successfully.', success: true }) }
    catch (error) { setFeedback({ message: apiError(error, 'Unable to delete announcement.') }) }
  }

  const visible = useMemo(() => announcements.filter(announcement =>
    (!communityFilter || String(announcement.communityId) === String(communityFilter)) &&
    (!buildingFilter || String(announcement.buildingId) === String(buildingFilter))
  ), [announcements, communityFilter, buildingFilter])

  return <div><div className="page-heading"><div><p className="eyebrow">COMMUNITY UPDATES</p><h2>Announcements</h2><p className="muted">{isScopedUser ? 'Important updates for your community and building.' : 'Publish important updates to residents.'}</p></div>{canManage && <button className="primary-button compact-button" onClick={() => { setEditing(null); setShowForm(true) }}>+ New announcement</button>}</div><Feedback {...feedback} />{canManage && (showForm || editing) && <div className="form-card"><h3>{editing ? 'Edit announcement' : 'New announcement'}</h3><AnnouncementForm communities={communities} buildings={buildings} initialValue={editing} onCommunityChange={value => changeCommunity(value)} onSubmit={submit} onCancel={() => { setEditing(null); setShowForm(false) }} loading={saving} /></div>}{canManage && <div className="filter-bar announcement-filters"><label>Community<select value={communityFilter} onChange={event => changeCommunity(event.target.value)}><option value="">All communities</option>{communities.map(community => <option key={community.id} value={community.id}>{community.name}</option>)}</select></label><label>Building<select value={buildingFilter} onChange={event => changeBuilding(event.target.value)} disabled={!communityFilter}><option value="">All buildings</option>{buildings.map(building => <option key={building.id} value={building.id}>{building.name}</option>)}</select></label></div>}{loading ? <Loading message="Loading announcements..." /> : visible.length === 0 ? <div className="empty-card"><h2>No announcements found</h2><p className="muted">Published updates will appear here.</p></div> : <div className="announcement-grid">{visible.map(announcement => <article className="announcement-card" key={announcement.id}><div className="announcement-card-header"><span className="community-tag">{announcement.buildingName || 'Community-wide'}</span><small>{date(announcement.createdAt)}</small></div><h3>{announcement.title}</h3><p>{announcement.message}</p><div className="announcement-meta"><span>{announcement.communityName || `Community #${announcement.communityId}`}</span><span>By {announcement.createdByName || `#${announcement.createdById}`}</span></div>{canManage && <div className="actions announcement-actions">{<button onClick={() => { setEditing(announcement); setShowForm(false); changeCommunity(String(announcement.communityId), true) }}>Edit</button>}{canDelete && <button className="danger-link" onClick={() => remove(announcement)}>Delete</button>}</div>}</article>)}</div>}</div>
}
