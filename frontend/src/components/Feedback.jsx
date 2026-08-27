import React from 'react'

export default function Feedback({ message, success = false }) {
  if (!message) return null
  return <div className={success ? 'success-banner' : 'error-banner'}>{message}</div>
}
