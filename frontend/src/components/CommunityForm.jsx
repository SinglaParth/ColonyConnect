import React, { useEffect, useState } from 'react'

const empty = { name: '', address: '', city: '', state: '', pincode: '' }

export default function CommunityForm({ initialValue, onSubmit, onCancel, loading }) {
  const [form, setForm] = useState(initialValue || empty)
  useEffect(() => setForm(initialValue || empty), [initialValue])

  function change(event) {
    setForm({ ...form, [event.target.name]: event.target.value })
  }

  function submit(event) {
    event.preventDefault()
    onSubmit(form)
  }

  return <form className="entity-form" onSubmit={submit}>
    <div className="form-grid">
      {['name', 'address', 'city', 'state', 'pincode'].map(field => <label key={field}>{field === 'pincode' ? 'Pincode' : field.charAt(0).toUpperCase() + field.slice(1)}<input name={field} value={form[field] || ''} onChange={change} required /></label>)}
    </div>
    <div className="form-actions"><button type="button" className="secondary-button" onClick={onCancel}>Cancel</button><button className="primary-button inline-button" disabled={loading}>{loading ? 'Saving...' : initialValue ? 'Save changes' : 'Create community'}</button></div>
  </form>
}
