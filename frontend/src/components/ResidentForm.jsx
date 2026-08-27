import React, { useEffect, useState } from 'react'

export default function ResidentForm({ communities, buildings, initialValue, onCommunityChange, onSubmit, onCancel, loading }) {
  const [form, setForm] = useState({
    name: initialValue?.name || '',
    email: initialValue?.email || '',
    password: '',
    communityId: initialValue?.communityId || '',
    buildingId: initialValue?.buildingId || ''
  })

  useEffect(() => setForm({
    name: initialValue?.name || '',
    email: initialValue?.email || '',
    password: '',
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
    const payload = { ...form, communityId: Number(form.communityId), buildingId: Number(form.buildingId) }
    if (!payload.password) delete payload.password
    onSubmit(payload)
  }

  return <form className="entity-form" onSubmit={submit}>
    <div className="form-grid">
      <label>Name<input name="name" value={form.name} onChange={change} required /></label>
      <label>Email<input name="email" type="email" value={form.email} onChange={change} required /></label>
      {!initialValue && <label>Password<input name="password" type="password" value={form.password} onChange={change} required minLength="6" /></label>}
      {initialValue && <label>New password <span className="optional">(optional)</span><input name="password" type="password" value={form.password} onChange={change} minLength="6" /></label>}
      <label>Community<select name="communityId" value={form.communityId} onChange={change} required><option value="">Select a community</option>{communities.map(community => <option key={community.id} value={community.id}>{community.name}</option>)}</select></label>
      <label>Building<select name="buildingId" value={form.buildingId} onChange={change} required disabled={!form.communityId}><option value="">Select a building</option>{buildings.map(building => <option key={building.id} value={building.id}>{building.name}</option>)}</select></label>
    </div>
    <div className="form-actions"><button type="button" className="secondary-button" onClick={onCancel}>Cancel</button><button className="primary-button inline-button" disabled={loading}>{loading ? 'Saving...' : initialValue ? 'Save changes' : 'Create resident'}</button></div>
  </form>
}
