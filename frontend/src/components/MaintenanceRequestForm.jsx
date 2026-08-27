import React, { useEffect, useState } from 'react'

const categories = ['PLUMBING', 'ELECTRICAL', 'ELEVATOR', 'CLEANING', 'APPLIANCE', 'COMMON_AREA', 'OTHER']
const priorities = ['LOW', 'MEDIUM', 'HIGH', 'URGENT']

export default function MaintenanceRequestForm({ initialValue, onSubmit, onCancel, loading }) {
  const [form, setForm] = useState({ title: '', description: '', category: '', priority: 'MEDIUM' })
  useEffect(() => setForm(initialValue ? { title: initialValue.title, description: initialValue.description, category: initialValue.category, priority: initialValue.priority || 'MEDIUM' } : { title: '', description: '', category: '', priority: 'MEDIUM' }), [initialValue])
  function change(event) { setForm({ ...form, [event.target.name]: event.target.value }) }
  function submit(event) { event.preventDefault(); onSubmit(form) }
  return <form className="entity-form" onSubmit={submit}><div className="form-grid">
    <label>Title<input name="title" value={form.title} onChange={change} required /></label>
    <label>Category<select name="category" value={form.category} onChange={change} required><option value="">Select a category</option>{categories.map(value => <option key={value} value={value}>{value.replaceAll('_', ' ')}</option>)}</select></label>
    <label>Priority<select name="priority" value={form.priority} onChange={change}>{priorities.map(value => <option key={value} value={value}>{value}</option>)}</select></label>
    <label className="full-width">Description<textarea name="description" value={form.description} onChange={change} required rows="4" /></label>
  </div><div className="form-actions"><button type="button" className="secondary-button" onClick={onCancel}>Cancel</button><button className="primary-button inline-button" disabled={loading}>{loading ? 'Saving...' : initialValue ? 'Save changes' : 'Submit request'}</button></div></form>
}
