import React from 'react'

export default function Loading({ message = 'Loading...' }) {
  return <div className="state-card"><span className="spinner" />{message}</div>
}
