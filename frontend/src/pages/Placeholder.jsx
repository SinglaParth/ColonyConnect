import React from 'react'
import { useLocation } from 'react-router-dom'

export default function Placeholder() {
  const { pathname } = useLocation()
  const title = pathname.split('/')[1]?.replaceAll('-', ' ') || 'Module'
  return <div className="empty-card"><div className="empty-icon">*</div><p className="eyebrow">COMING NEXT</p><h2>{title.charAt(0).toUpperCase() + title.slice(1)}</h2><p className="muted">The {title} workspace will be available in a future phase. Your backend APIs are ready.</p></div>
}
