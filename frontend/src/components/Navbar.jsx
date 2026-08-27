import React from 'react'
import { useAuth } from '../context/AuthContext'

export default function Navbar() {
  const { user, logout } = useAuth()
  return (
    <header className="topbar">
      <div>
        <p className="eyebrow">COMMUNITY OPERATIONS</p>
        <h1>Good to see you, {user?.name || 'there'}</h1>
      </div>
      <div className="profile">
        <div className="avatar">{(user?.name || 'U').charAt(0).toUpperCase()}</div>
        <div><strong>{user?.name}</strong><small>{user?.role?.replaceAll('_', ' ')}</small></div>
        <button className="logout-button" onClick={logout}>Log out</button>
      </div>
    </header>
  )
}
