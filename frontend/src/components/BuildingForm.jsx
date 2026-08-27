import React, { useEffect, useState } from 'react'

export default function BuildingForm({ communities, initialValue, onSubmit, onCancel, loading }) {
  const [name, setName] = useState(initialValue?.name || '')
  const [communityId, setCommunityId] = useState(initialValue?.communityId || '')
  useEffect(() => { setName(initialValue?.name || ''); setCommunityId(initialValue?.communityId || '') }, [initialValue])
  function submit(event) {
    event.preventDefault()
    onSubmit({ name, communityId: Number(communityId) })
  }
  return <form className="entity-form" onSubmit={submit}>
    <div className="form-grid"><label>Building name<input value={name} onChange={event => setName(event.target.value)} required /></label><label>Community<select value={communityId} onChange={event => setCommunityId(event.target.value)} required><option value="">Select a community</option>{communities.map(community => <option key={community.id} value={community.id}>{community.name}</option>)}</select></label></div>
    <div className="form-actions"><button type="button" className="secondary-button" onClick={onCancel}>Cancel</button><button className="primary-button inline-button" disabled={loading || !communityId}>{loading ? 'Saving...' : initialValue ? 'Save changes' : 'Create building'}</button></div>
  </form>
}
