import React, { useState } from 'react'
import { Navigate, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

export default function Login() {
  const { auth, login } = useAuth()
  const navigate = useNavigate()
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  if (auth?.token) return <Navigate to="/dashboard" replace />

  async function submit(event) {
    event.preventDefault()
    setLoading(true)
    setError('')
    try {
      await login(email, password)
      navigate('/dashboard', { replace: true })
    } catch (err) {
      setError(err.response?.data?.error || 'Unable to connect. Check your credentials and try again.')
    } finally {
      setLoading(false)
    }
  }

  return <div className="login-page"><div className="login-art"><div className="logo-large">CC</div><h1>Colony<span>Connect</span></h1><p>One connected space for every community.</p></div><form className="login-card" onSubmit={submit}><p className="eyebrow">WELCOME BACK</p><h2>Sign in to your workspace</h2><p className="muted">Manage your community with clarity.</p>{error && <div className="error-banner">{error}</div>}<label>Email<input type="email" value={email} onChange={e => setEmail(e.target.value)} required autoComplete="email" /></label><label>Password<input type="password" value={password} onChange={e => setPassword(e.target.value)} required autoComplete="current-password" /></label><button className="primary-button" disabled={loading}>{loading ? 'Signing in...' : 'Sign in'}</button></form></div>
}
