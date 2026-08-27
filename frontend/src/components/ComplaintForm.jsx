import React, { useEffect, useState } from 'react'

const categories = ['PLUMBING', 'ELECTRICITY', 'CLEANLINESS', 'SECURITY', 'NOISE', 'OTHER']

export default function ComplaintForm({ initialValue, onSubmit, onCancel, loading }) {
  const [form, setForm] = useState({ title: '', description: '', category: '' })
  useEffect(() => setForm(initialValue || { title: '', description: '', category: '' }), [initialValue])
  function change(event) { setForm({ ...form, [event.target.name]: event.target.value }) }
  function submit(event) { event.preventDefault(); onSubmit(form) }
  return <form className="entity-form" onSubmit={submit}>
    <div className="form-grid">
      <label>Title<input name="title" value={form.title} onChange={change} required /></label>
      <label>Category<select name="category" value={form.category} onChange={change} required><option value="">Select a category</option>{categories.map(category => <option key={category} value={category}>{category.replace('_', ' ')}</option>)}</select></label>
      <label className="full-width">Description<textarea name="description" value={form.description} onChange={change} required rows="4" /></label>
    </div>
    <div className="form-actions"><button type="button" className="secondary-button" onClick={onCancel}>Cancel</button><button className="primary-button inline-button" disabled={loading}>{loading ? 'Saving...' : 'Create complaint'}</button></div>
  </form>
}
