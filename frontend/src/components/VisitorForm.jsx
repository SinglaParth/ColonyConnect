import React, { useEffect, useState } from 'react'

export default function VisitorForm({ communities, buildings, residents, onCommunityChange, onSubmit, onCancel, loading }) {
  const [form, setForm] = useState({ name: '', phoneNumber: '', purpose: '', communityId: '', buildingId: '', residentHostId: '' })
  useEffect(() => setForm({ name: '', phoneNumber: '', purpose: '', communityId: '', buildingId: '', residentHostId: '' }), [])
  function change(event) {
    const { name, value } = event.target
    setForm({ ...form, [name]: value })
    if (name === 'communityId') onCommunityChange(value)
  }
  function submit(event) {
    event.preventDefault()
    const payload = { ...form, communityId: Number(form.communityId), buildingId: Number(form.buildingId), residentHostId: form.residentHostId ? Number(form.residentHostId) : null }
    onSubmit(payload)
  }
  return <form className="entity-form" onSubmit={submit}><div className="form-grid">
    <label>Visitor name<input name="name" value={form.name} onChange={change} required /></label>
    <label>Phone number<input name="phoneNumber" value={form.phoneNumber} onChange={change} required /></label>
    <label>Community<select name="communityId" value={form.communityId} onChange={change} required><option value="">Select a community</option>{communities.map(item => <option key={item.id} value={item.id}>{item.name}</option>)}</select></label>
    <label>Building<select name="buildingId" value={form.buildingId} onChange={change} required disabled={!form.communityId}><option value="">Select a building</option>{buildings.map(item => <option key={item.id} value={item.id}>{item.name}</option>)}</select></label>
    <label>Resident host <span className="optional">(optional)</span><select name="residentHostId" value={form.residentHostId} onChange={change} disabled={!form.buildingId}><option value="">No host specified</option>{residents.map(item => <option key={item.id} value={item.id}>{item.name}</option>)}</select></label>
    <label className="full-width">Purpose<textarea name="purpose" value={form.purpose} onChange={change} required rows="4" /></label>
  </div><div className="form-actions"><button type="button" className="secondary-button" onClick={onCancel}>Cancel</button><button className="primary-button inline-button" disabled={loading}>{loading ? 'Saving...' : 'Register visitor'}</button></div></form>
}
