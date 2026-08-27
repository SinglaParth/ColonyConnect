import React, { useEffect, useState } from 'react'

export default function AnnouncementForm({ communities, buildings, initialValue, onCommunityChange, onSubmit, onCancel, loading }) {
  const [form, setForm] = useState({
    title: initialValue?.title || '',
    message: initialValue?.message || '',
    communityId: initialValue?.communityId || '',
    buildingId: initialValue?.buildingId || ''
  })

  useEffect(() => setForm({
    title: initialValue?.title || '',
    message: initialValue?.message || '',
    communityId: initialValue?.communityId || '',
    buildingId: initialValue?.buildingId || ''
  }), [initialValue])

  function change(event) {
    const { name, value } = event.target
    setForm({ ...form, [name]: value })
    if (name === 'communityId') onCommunityChange(value)
  }

  function submit(event) {
    event.preventDefault()
    onSubmit({
      ...form,
      communityId: Number(form.communityId),
      buildingId: form.buildingId ? Number(form.buildingId) : null
    })
  }

  return <form className="entity-form" onSubmit={submit}>
    <div className="form-grid">
      <label>Title<input name="title" value={form.title} onChange={change} required /></label>
      <label>Community<select name="communityId" value={form.communityId} onChange={change} required><option value="">Select a community</option>{communities.map(community => <option key={community.id} value={community.id}>{community.name}</option>)}</select></label>
      <label className="full-width">Message<textarea name="message" value={form.message} onChange={change} required rows="5" /></label>
      <label>Building <span className="optional">(optional)</span><select name="buildingId" value={form.buildingId} onChange={change} disabled={!form.communityId}><option value="">Community-wide</option>{buildings.map(building => <option key={building.id} value={building.id}>{building.name}</option>)}</select></label>
    </div>
    <div className="form-actions"><button type="button" className="secondary-button" onClick={onCancel}>Cancel</button><button className="primary-button inline-button" disabled={loading}>{loading ? 'Saving...' : initialValue ? 'Save changes' : 'Publish announcement'}</button></div>
  </form>
}
